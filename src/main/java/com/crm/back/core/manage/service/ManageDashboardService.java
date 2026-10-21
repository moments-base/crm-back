package com.crm.back.core.manage.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.core.mail.google.auth.service.GmailTeamMemberService;
import com.crm.back.core.manage.controller.dto.GmailPendingReplyResponse;
import com.crm.back.core.manage.controller.dto.ManageHomeResponse;
import com.crm.back.core.manage.controller.dto.ManageDailyPerformanceResponse;
import com.crm.back.core.manage.controller.dto.ManageDailyPerformanceResponse.Day;
import com.crm.back.data.entity.customer.CustomerFunnelStatus;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.repository.customer.CustomerRepository;
import com.crm.back.data.repository.mail.GmailMessageRepository;
import com.crm.back.data.repository.mail.GmailMessageRepository.GmailDailyPerformanceCount;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ManageDashboardService {

    private static final ZoneId KOREA_ZONE = ZoneId.of("Asia/Seoul");
    private static final int HOME_PENDING_REPLY_LIMIT = 5;

    private final GmailTeamMemberService teamMemberService;
    private final GmailMessageRepository messageRepository;
    private final CustomerRepository customerRepository;
    private final GmailManageService gmailManageService;

    public ManageHomeResponse getHome(UUID teamId, UUID memberId) {
        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        LocalDateTime periodStart = LocalDate.now(KOREA_ZONE).atStartOfDay();
        List<GmailPendingReplyResponse> pendingReplies = gmailManageService
                .getPendingReplies(teamId, memberId);

        return ManageHomeResponse.builder()
                .timezone(KOREA_ZONE.getId())
                .periodStart(periodStart)
                .pendingReplyCount(pendingReplies.size())
                .newReplyThreadCount(messageRepository.countNewReplyThreads(
                        teamMember.getId(),
                        periodStart
                ))
                .newLeadCount(customerRepository
                        .countByTeamIdAndFunnelStatusAndCreatedAtGreaterThanEqual(
                                teamId,
                                CustomerFunnelStatus.POTENTIAL,
                                periodStart
                        ))
                .pendingReplies(pendingReplies.stream()
                        .limit(HOME_PENDING_REPLY_LIMIT)
                        .toList())
                .build();
    }

    public ManageDailyPerformanceResponse getDailyPerformance(
            UUID teamId,
            UUID memberId,
            int numberOfDays
    ) {
        if (numberOfDays < 1 || numberOfDays > 365) {
            throw new IllegalArgumentException("조회 기간은 1일 이상 365일 이하여야 합니다.");
        }

        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        LocalDate today = LocalDate.now(KOREA_ZONE);
        LocalDate rangeStart = today.minusDays(numberOfDays - 1L);
        LocalDateTime from = rangeStart.atStartOfDay();
        LocalDateTime to = today.plusDays(1).atStartOfDay();
        Map<LocalDate, GmailDailyPerformanceCount> countsByDate = messageRepository
                .findDailyPerformanceCounts(teamMember.getId(), from, to)
                .stream()
                .collect(Collectors.toMap(
                        GmailDailyPerformanceCount::getDate,
                        Function.identity()
                ));

        List<Day> days = java.util.stream.IntStream.range(0, numberOfDays)
                .mapToObj(rangeStart::plusDays)
                .map(date -> toDay(date, countsByDate.get(date)))
                .toList();

        return ManageDailyPerformanceResponse.builder()
                .timezone(KOREA_ZONE.getId())
                .cohortType("SENT_DAY")
                .from(rangeStart)
                .to(today)
                .days(days)
                .build();
    }

    private Day toDay(LocalDate date, GmailDailyPerformanceCount count) {
        long total = count == null ? 0L : count.getTotalSentCount();
        long opened = count == null ? 0L : count.getOpenedCount();
        long replied = count == null ? 0L : count.getRepliedCount();
        return Day.builder()
                .date(date)
                .totalSentCount(total)
                .openedCount(opened)
                .repliedCount(replied)
                .openRate(percentage(opened, total))
                .replyRate(percentage(replied, total))
                .build();
    }

    private double percentage(long count, long total) {
        if (total == 0L) {
            return 0.0;
        }
        return Math.round(count * 10000.0 / total) / 100.0;
    }
}
