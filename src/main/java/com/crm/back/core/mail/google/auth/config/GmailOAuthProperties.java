package com.crm.back.core.mail.google.auth.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

@Getter
@Component
public class GmailOAuthProperties {

    private final String clientId;

    private final String clientSecret;

    private final String redirectUri;

    private final String tokenEncryptionKey;

    private final List<String> scopes;

    private final Duration stateTtl;

    public GmailOAuthProperties(
            @Value("${GMAIL_OAUTH_CLIENT_ID:${oauth2.google.client-id:}}") String clientId,
            @Value("${GMAIL_OAUTH_CLIENT_SECRET:${oauth2.google.client-secret:}}") String clientSecret,
            @Value("${GMAIL_OAUTH_REDIRECT_URI:https://momentsbase.com/dashboard/customer/mail/google/callback}") String redirectUri,
            @Value("${GMAIL_TOKEN_ENCRYPTION_KEY:${jwt.secret:}}") String tokenEncryptionKey,
            @Value("${GMAIL_OAUTH_SCOPES:openid,https://www.googleapis.com/auth/userinfo.email,https://www.googleapis.com/auth/gmail.send,https://www.googleapis.com/auth/gmail.readonly}") String scopes,
            @Value("${GMAIL_OAUTH_STATE_TTL_SECONDS:600}") long stateTtlSeconds
    ) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;
        this.tokenEncryptionKey = tokenEncryptionKey;
        this.scopes = Arrays.stream(scopes.split(","))
                .map(String::trim)
                .filter(scope -> !scope.isBlank())
                .distinct()
                .toList();
        this.stateTtl = Duration.ofSeconds(stateTtlSeconds);
    }

    public void validate() {
        if (clientId == null || clientId.isBlank() || clientId.contains("placeholder")) {
            throw new IllegalStateException("GMAIL_OAUTH_CLIENT_ID가 설정되지 않았습니다.");
        }
        if (clientSecret == null || clientSecret.isBlank() || clientSecret.contains("placeholder")) {
            throw new IllegalStateException("GMAIL_OAUTH_CLIENT_SECRET이 설정되지 않았습니다.");
        }
        if (redirectUri == null || redirectUri.isBlank()) {
            throw new IllegalStateException("GMAIL_OAUTH_REDIRECT_URI가 설정되지 않았습니다.");
        }
        if (tokenEncryptionKey == null || tokenEncryptionKey.length() < 32) {
            throw new IllegalStateException("GMAIL_TOKEN_ENCRYPTION_KEY는 32자 이상이어야 합니다.");
        }
        if (scopes.isEmpty()) {
            throw new IllegalStateException("GMAIL_OAUTH_SCOPES가 비어 있습니다.");
        }
        if (stateTtl.isZero() || stateTtl.isNegative()) {
            throw new IllegalStateException("GMAIL_OAUTH_STATE_TTL_SECONDS는 양수여야 합니다.");
        }
    }
}
