package com.crm.back.core.mail.google.send.controller.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.crm.back.data.entity.mail.GmailMessage;

import lombok.Builder;

@Builder
public record GmailMessageListResponse(
        UUID messageId,
        UUID bulkMessageId,
        String bulkTitle,
        String bulkDescription,
        String googleMessageId,
        String threadId,
        String senderEmail,
        List<String> to,
        List<String> cc,
        List<String> bcc,
        String subject,
        String body,
        boolean html,
        LocalDateTime sentAt,
        boolean opened,
        List<LocalDateTime> openedAt,
        int openCount,
        boolean hasReply
) {

    public static GmailMessageListResponse from(GmailMessage message) {
        return from(message, false);
    }

    public static GmailMessageListResponse from(GmailMessage message, boolean hasReply) {
        List<LocalDateTime> openedAt = List.copyOf(message.getOpenedAt());

        return GmailMessageListResponse.builder()
                .messageId(message.getId())
                .bulkMessageId(message.getBulkMessage() == null
                        ? null
                        : message.getBulkMessage().getId())
                .bulkTitle(message.getBulkMessage() == null
                        ? null
                        : message.getBulkMessage().getTitle())
                .bulkDescription(message.getBulkMessage() == null
                        ? null
                        : message.getBulkMessage().getDescription())
                .googleMessageId(message.getGmailMessageId())
                .threadId(message.getThreadId())
                .senderEmail(message.getSenderEmail())
                .to(parseRecipients(message.getToRecipients()))
                .cc(parseRecipients(message.getCcRecipients()))
                .bcc(parseRecipients(message.getBccRecipients()))
                .subject(message.getSubject())
                .body(message.getBody())
                .html(message.isHtml())
                .sentAt(message.getCreatedAt())
                .opened(!openedAt.isEmpty())
                .openedAt(openedAt)
                .openCount(openedAt.size())
                .hasReply(hasReply)
                .build();
    }

    private static List<String> parseRecipients(String recipients) {
        if (recipients == null || recipients.isBlank()) {
            return List.of();
        }
        return recipients.lines().toList();
    }
}
