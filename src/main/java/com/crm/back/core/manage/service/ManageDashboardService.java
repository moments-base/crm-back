package com.crm.back.core.manage.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.ChronoUnit;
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
import com.crm.back.core.manage.controller.dto.ManageWeeklyPerformanceResponse;
import com.crm.back.core.manage.controller.dto.ManageWeeklyPerformanceResponse.Week;
import com.crm.back.data.entity.customer.CustomerFunnelStatus;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.repository.customer.CustomerRepository;
import com.crm.back.data.repository.mail.GmailMessageRepository;
import com.crm.back.data.repository.mail.GmailMessageRepository.GmailWeeklyPerformanceCount;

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

    public ManageWeeklyPerformanceResponse getWeeklyPerformance(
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
        LocalDate firstWeekStart = rangeStart
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate currentWeekStart = today
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDateTime from = rangeStart.atStartOfDay();
        LocalDateTime to = today.plusDays(1).atStartOfDay();
        Map<LocalDate, GmailWeeklyPerformanceCount> countsByWeek = messageRepository
                .findWeeklyPerformanceCounts(teamMember.getId(), from, to)
                .stream()
                .collect(Collectors.toMap(
                        GmailWeeklyPerformanceCount::getWeekStart,
                        Function.identity()
                ));

        int weekCount = Math.toIntExact(
                ChronoUnit.WEEKS.between(firstWeekStart, currentWeekStart) + 1L
        );
        List<Week> weeks = java.util.stream.IntStream.range(0, weekCount)
                .mapToObj(index -> firstWeekStart.plusWeeks(index))
                .map(weekStart -> toWeek(
                        weekStart,
                        rangeStart,
                        today,
                        countsByWeek.get(weekStart)
                ))
                .toList();

        return ManageWeeklyPerformanceResponse.builder()
                .timezone(KOREA_ZONE.getId())
                .cohortType("SENT_WEEK")
                .from(rangeStart)
                .to(today)
                .weeks(weeks)
                .build();
    }

    private Week toWeek(
            LocalDate bucketWeekStart,
            LocalDate rangeStart,
            LocalDate rangeEnd,
            GmailWeeklyPerformanceCount count
    ) {
        long total = count == null ? 0L : count.getTotalSentCount();
        long opened = count == null ? 0L : count.getOpenedCount();
        long replied = count == null ? 0L : count.getRepliedCount();
        return Week.builder()
                .weekStart(bucketWeekStart.isBefore(rangeStart)
                        ? rangeStart
                        : bucketWeekStart)
                .weekEnd(bucketWeekStart.plusDays(6).isAfter(rangeEnd)
                        ? rangeEnd
                        : bucketWeekStart.plusDays(6))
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
