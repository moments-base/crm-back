package com.crm.back.core.manage.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.UUID;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.core.mail.google.auth.service.GmailTeamMemberService;
import com.crm.back.core.manage.controller.dto.GmailManageSummaryResponse;
import com.crm.back.core.manage.controller.dto.GmailBulkPerformanceResponse;
import com.crm.back.core.mail.google.send.controller.dto.GmailMessageListResponse;
import com.crm.back.data.entity.mail.GmailMessageDirection;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.repository.mail.GmailMessageRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GmailManageService {

    private final GmailTeamMemberService teamMemberService;
    private final GmailMessageRepository messageRepository;

    public GmailManageSummaryResponse getSummary(UUID teamId, UUID memberId) {
        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        UUID teamMemberId = teamMember.getId();

        return GmailManageSummaryResponse.builder()
                .totalSentCount(messageRepository.countByTeamMemberIdAndThreadRootIsNullAndDirectionAndDeletedFalse(
                        teamMemberId,
                        GmailMessageDirection.OUTGOING
                ))
                .openedCount(messageRepository.countOpenedRootMessages(teamMemberId))
                .repliedCount(messageRepository.countRepliedRootMessages(teamMemberId))
                .build();
    }

    public List<GmailBulkPerformanceResponse> getBulkPerformance(
            UUID teamId,
            UUID memberId
    ) {
        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        List<GmailBulkPerformanceResponse> sorted = messageRepository
                .findBulkPerformanceCounts(teamMember.getId())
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

    public List<GmailMessageListResponse> getUnrepliedMessages(
            UUID teamId,
            UUID memberId
    ) {
        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        return messageRepository
                .findUnrepliedRootMessagesOrderByLatest(teamMember.getId())
                .stream()
                .map(message -> GmailMessageListResponse.from(message, false))
                .toList();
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
