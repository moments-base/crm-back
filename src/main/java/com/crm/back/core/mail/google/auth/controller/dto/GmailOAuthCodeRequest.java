package com.crm.back.core.mail.google.auth.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record GmailOAuthCodeRequest(
        @NotBlank String code,
        @NotBlank String state
) {
}
