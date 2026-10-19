package com.crm.back.core.mail.google.auth.controller.dto;

import java.time.LocalDateTime;

import lombok.Builder;

public final class GmailOAuthResponse {

    private GmailOAuthResponse() {
    }

    @Builder
    public record AuthorizationUrl(
            String authorizationUrl,
            LocalDateTime stateExpiresAt
    ) {
    }

    @Builder
    public record Connection(
            boolean connected,
            String email,
            LocalDateTime connectedAt
    ) {
        public static Connection disconnected() {
            return Connection.builder()
                    .connected(false)
                    .build();
        }
    }
}
