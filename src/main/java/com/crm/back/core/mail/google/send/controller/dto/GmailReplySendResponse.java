package com.crm.back.core.mail.google.send.controller.dto;

import java.util.List;
import java.util.UUID;

import lombok.Builder;

@Builder
public record GmailReplySendResponse(
        UUID messageId,
        String googleMessageId,
        String threadId,
        List<String> labelIds
) {
}
