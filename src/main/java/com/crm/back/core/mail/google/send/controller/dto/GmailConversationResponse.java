package com.crm.back.core.mail.google.send.controller.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import lombok.Builder;

@Builder
public record GmailConversationResponse(
        UUID messageId,
        String threadId,
        List<Message> messages
) {

    @Builder
    public record Message(
            UUID id,
            UUID threadRootMessageId,
            Integer replyOrder,
            String googleMessageId,
            Direction direction,
            String from,
            List<String> to,
            List<String> cc,
            String subject,
            LocalDateTime sentAt,
            String body,
            boolean html
    ) {
    }

    public enum Direction {
        INCOMING,
        OUTGOING
    }
}
