package com.crm.back.core.mail.google.send.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record GmailReplySendRequest(
        @NotBlank String body,
        boolean html,
        boolean replyAll
) {
}
