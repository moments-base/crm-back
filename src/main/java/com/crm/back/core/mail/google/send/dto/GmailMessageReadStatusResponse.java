package com.crm.back.core.mail.google.send.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import lombok.Builder;

@Builder
public record GmailMessageReadStatusResponse(
        UUID messageId,
        String googleMessageId,
        boolean opened,
        List<LocalDateTime> openedAt,
        int openCount
) {
}
