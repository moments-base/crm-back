package com.crm.back.core.mail.google.send.service;

import com.crm.back.core.mail.google.auth.service.GmailTeamMemberService;
import com.crm.back.core.mail.google.send.controller.dto.GmailMessageListResponse;
import com.crm.back.core.mail.google.send.controller.dto.GmailSendRequest;
import com.crm.back.core.mail.google.send.controller.dto.GmailSendRequest.GmailSendTo;
import com.crm.back.data.entity.mail.GmailMessage;
import com.crm.back.data.entity.mail.GmailBulkMessage;
import com.crm.back.data.entity.mail.GmailMessageDirection;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.repository.mail.GmailMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GmailMessageRecordService {

    private static final ZoneId KOREA_ZONE = ZoneId.of("Asia/Seoul");

    private final GmailMessageRepository messageRepository;
    private final GmailTeamMemberService teamMemberService;

    @Transactional
    public void recordSent(
            UUID messageId,
            TeamMember teamMember,
            String senderEmail,
            GmailSendRequest request,
            GmailSendTo recipient,
            GmailBulkMessage bulkMessage,
            String googleMessageId,
            String threadId
    ) {
        messageRepository.save(GmailMessage.builder()
                .id(messageId)
                .team(teamMember.getTeam())
                .teamMember(teamMember)
                .bulkMessage(bulkMessage)
                .gmailMessageId(googleMessageId)
                .threadId(threadId)
                .senderEmail(senderEmail)
                .toRecipients(recipient.to())
                .ccRecipients(serializeRecipients(request.cc()))
                .bccRecipients(serializeRecipients(request.bcc()))
                .subject(request.subject())
                .body(request.body())
                .html(request.html())
                .direction(GmailMessageDirection.OUTGOING)
                .sentAt(LocalDateTime.now())
                .build());
    }

    @Transactional
    public void markOpened(UUID messageId) {
        messageRepository.findById(messageId)
                .ifPresent(message -> message.markOpened(LocalDateTime.now()));
    }

    public List<GmailMessageListResponse> getSentMessages(
            UUID teamId,
            UUID memberId,
            int numberOfWeeks
    ) {
        if (numberOfWeeks < 1 || numberOfWeeks > 12) {
            throw new IllegalArgumentException("조회 주차는 1주 이상 12주 이하여야 합니다.");
        }

        UUID teamMemberId = teamMemberService.getTeamMember(teamId, memberId).getId();
        LocalDate currentWeekStart = LocalDate.now(KOREA_ZONE)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDateTime from = currentWeekStart
                .minusWeeks(numberOfWeeks - 1L)
                .atStartOfDay();
        LocalDateTime to = currentWeekStart.plusWeeks(1).atStartOfDay();
        List<GmailMessage> messages = messageRepository
                .findSentRootMessagesInPeriod(teamMemberId, from, to);
        Set<UUID> repliedMessageIds = Set.copyOf(
                messageRepository.findThreadRootIdsWithIncomingReply(teamMemberId)
        );

        return messages
                .stream()
                .map(message -> GmailMessageListResponse.from(
                        message,
                        repliedMessageIds.contains(message.getId())
                ))
                .toList();
    }

    private String serializeRecipients(List<String> recipients) {
        if (recipients == null || recipients.isEmpty()) {
            return "";
        }
        return String.join("\n", recipients);
    }
}
