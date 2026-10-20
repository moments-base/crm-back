package com.crm.back.core.manage.controller.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.crm.back.data.entity.mail.GmailMessage;

import lombok.Builder;

@Builder
public record GmailPendingReplyResponse(
        UUID messageId,
        UUID threadRootMessageId,
        String googleMessageId,
        String threadId,
        String senderEmail,
        List<String> to,
        List<String> cc,
        String subject,
        String body,
        boolean html,
        LocalDateTime receivedAt
) {

    public static GmailPendingReplyResponse from(GmailMessage message) {
        return GmailPendingReplyResponse.builder()
                .messageId(message.getId())
                .threadRootMessageId(message.getThreadRoot().getId())
                .googleMessageId(message.getGmailMessageId())
                .threadId(message.getThreadId())
                .senderEmail(message.getSenderEmail())
                .to(parseRecipients(message.getToRecipients()))
                .cc(parseRecipients(message.getCcRecipients()))
                .subject(message.getSubject())
                .body(message.getBody())
                .html(message.isHtml())
                .receivedAt(message.getSentAt() == null
                        ? message.getCreatedAt()
                        : message.getSentAt())
                .build();
    }

    private static List<String> parseRecipients(String recipients) {
        if (recipients == null || recipients.isBlank()) {
            return List.of();
        }
        return recipients.lines().filter(value -> !value.isBlank()).toList();
    }
}
