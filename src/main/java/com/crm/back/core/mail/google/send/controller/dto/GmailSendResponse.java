package com.crm.back.core.mail.google.send.controller.dto;

import java.util.List;
import java.util.UUID;

import lombok.Builder;

@Builder
public record GmailSendResponse(
        UUID bulkMessageId,
        List<Message> messages
) {

    @Builder
    public record Message(
            UUID messageId,
            String recipientEmail,
            String googleMessageId,
            String threadId,
            List<String> labelIds
    ) {
    }
}
