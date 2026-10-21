package com.crm.back.core.mail.google.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

@ConfigurationProperties(prefix = "gmail.oauth")
public class GmailOAuthProperties {

    private final String clientId;

    private final String clientSecret;

    private final String redirectUri;

    private final String tokenEncryptionKey;

    private final List<String> scopes;

    private final Duration stateTtl;

    public GmailOAuthProperties(
            String clientId,
            String clientSecret,
            String redirectUri,
            String tokenEncryptionKey,
            List<String> scopes,
            Duration stateTtl
    ) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;
        this.tokenEncryptionKey = tokenEncryptionKey;
        this.scopes = scopes == null
                ? List.of()
                : scopes.stream()
                        .map(String::trim)
                        .filter(scope -> !scope.isBlank())
                        .distinct()
                        .toList();
        this.stateTtl = stateTtl;
    }

    public String getClientId() {
        return clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public String getRedirectUri() {
        return redirectUri;
    }

    public String getTokenEncryptionKey() {
        return tokenEncryptionKey;
    }

    public List<String> getScopes() {
        return scopes;
    }

    public Duration getStateTtl() {
        return stateTtl;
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
        if (stateTtl == null || stateTtl.isZero() || stateTtl.isNegative()) {
            throw new IllegalStateException("GMAIL_OAUTH_STATE_TTL_SECONDS는 양수여야 합니다.");
        }
    }
}
