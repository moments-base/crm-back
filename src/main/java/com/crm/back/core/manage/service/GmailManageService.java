package com.crm.back.core.manage.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.core.mail.google.auth.service.GmailTeamMemberService;
import com.crm.back.core.manage.controller.dto.GmailManageSummaryResponse;
import com.crm.back.core.manage.controller.dto.GmailBulkPerformanceResponse;
import com.crm.back.core.manage.controller.dto.GmailPendingReplyResponse;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.repository.customer.CustomerRepository;
import com.crm.back.data.repository.mail.GmailMessageRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GmailManageService {

    private static final ZoneId KOREA_ZONE = ZoneId.of("Asia/Seoul");

    private final GmailTeamMemberService teamMemberService;
    private final GmailMessageRepository messageRepository;
    private final CustomerRepository customerRepository;

    public GmailManageSummaryResponse getSummary(
            UUID teamId,
            UUID memberId,
            int numberOfWeeks
    ) {
        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        Period period = periodOf(numberOfWeeks);
        var counts = messageRepository.findWeeklyPerformanceCounts(
                teamMember.getId(),
                period.from(),
                period.to()
        );

        return GmailManageSummaryResponse.builder()
                .totalSentCount(counts.stream()
                        .mapToLong(count -> count.getTotalSentCount())
                        .sum())
                .openedCount(counts.stream()
                        .mapToLong(count -> count.getOpenedCount())
                        .sum())
                .repliedCount(counts.stream()
                        .mapToLong(count -> count.getRepliedCount())
                        .sum())
                .build();
    }

    public List<GmailBulkPerformanceResponse> getBulkPerformance(
            UUID teamId,
            UUID memberId,
            int numberOfWeeks
    ) {
        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        Period period = periodOf(numberOfWeeks);
        List<GmailBulkPerformanceResponse> sorted = messageRepository
                .findBulkPerformanceCounts(
                        teamMember.getId(),
                        period.from(),
                        period.to()
                )
                .stream()
                .map(count -> {
                    long total = count.getTotalSentCount();
                    double openRate = percentage(count.getOpenedCount(), total);
                    double replyRate = percentage(count.getRepliedCount(), total);
                    return GmailBulkPerformanceResponse.builder()
                            .bulkMessageId(count.getBulkMessageId())
                            .title(count.getTitle())
                            .description(count.getDescription())
                            .totalSentCount(total)
                            .openedCount(count.getOpenedCount())
                            .repliedCount(count.getRepliedCount())
                            .openRate(openRate)
                            .replyRate(replyRate)
                            .performanceScore(round((openRate + replyRate) / 2.0))
                            .build();
                })
                .sorted(Comparator
                        .comparingDouble(GmailBulkPerformanceResponse::performanceScore)
                        .reversed()
                        .thenComparing(
                                Comparator.comparingDouble(GmailBulkPerformanceResponse::replyRate)
                                        .reversed()
                        )
                        .thenComparing(
                                Comparator.comparingDouble(GmailBulkPerformanceResponse::openRate)
                                        .reversed()
                        ))
                .toList();

        List<GmailBulkPerformanceResponse> ranked = new ArrayList<>(sorted.size());
        for (int index = 0; index < sorted.size(); index++) {
            GmailBulkPerformanceResponse result = sorted.get(index);
            ranked.add(GmailBulkPerformanceResponse.builder()
                    .rank(index + 1)
                    .bulkMessageId(result.bulkMessageId())
                    .title(result.title())
                    .description(result.description())
                    .totalSentCount(result.totalSentCount())
                    .openedCount(result.openedCount())
                    .repliedCount(result.repliedCount())
                    .openRate(result.openRate())
                    .replyRate(result.replyRate())
                    .performanceScore(result.performanceScore())
                    .build());
        }
        return List.copyOf(ranked);
    }

    public List<GmailPendingReplyResponse> getPendingReplies(
            UUID teamId,
            UUID memberId
    ) {
        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        Map<String, Customer> customerByEmail = customerRepository.findByTeamId(teamId)
                .stream()
                .filter(customer -> customer.getEmail() != null && !customer.getEmail().isBlank())
                .collect(Collectors.toMap(
                        customer -> normalizeEmail(customer.getEmail()),
                        Function.identity(),
                        (first, ignored) -> first
                ));

        return messageRepository
                .findPendingReplyMessagesOrderByLatest(teamMember.getId())
                .stream()
                .map(message -> GmailPendingReplyResponse.from(
                        message,
                        customerByEmail.get(normalizeEmail(message.getSenderEmail()))
                ))
                .toList();
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private Period periodOf(int numberOfWeeks) {
        if (numberOfWeeks < 1 || numberOfWeeks > 12) {
            throw new IllegalArgumentException("조회 주차는 1주 이상 12주 이하여야 합니다.");
        }

        LocalDate currentWeekStart = LocalDate.now(KOREA_ZONE)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return new Period(
                currentWeekStart.minusWeeks(numberOfWeeks - 1L).atStartOfDay(),
                currentWeekStart.plusWeeks(1).atStartOfDay()
        );
    }

    private record Period(LocalDateTime from, LocalDateTime to) {
    }

    private double percentage(long count, long total) {
        if (total == 0) {
            return 0.0;
        }
        return round(count * 100.0 / total);
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
