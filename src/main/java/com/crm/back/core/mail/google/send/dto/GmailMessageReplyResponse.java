package com.crm.back.core.mail.google.send.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import lombok.Builder;

@Builder
public record GmailMessageReplyResponse(
        UUID messageId,
        String threadId,
        boolean replied,
        int replyCount,
        List<Reply> replies
) {

    @Builder
    public record Reply(
            String googleMessageId,
            String from,
            String subject,
            LocalDateTime receivedAt,
            String body,
            boolean html
    ) {
    }
}
