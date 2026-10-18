package com.crm.back.core.mail.google.push.security;

import java.time.Instant;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.core.mail.google.push.config.GmailPushProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class GmailPubSubTokenVerifier {

    private static final String TOKEN_INFO_URL = "https://oauth2.googleapis.com/tokeninfo";

    private final RestClient restClient;
    private final GmailPushProperties properties;

    public void verify(String authorizationHeader) {
        properties.validate();
        if (!properties.enabled()) {
            throw new ForbiddenException("Gmail Push 알림이 활성화되지 않았습니다.");
        }
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new ForbiddenException("Pub/Sub 인증 토큰이 없습니다.");
        }

        String token = authorizationHeader.substring("Bearer ".length()).trim();
        if (token.isBlank()) {
            throw new ForbiddenException("Pub/Sub 인증 토큰이 없습니다.");
        }

        TokenInfo tokenInfo;
        try {
            var uri = UriComponentsBuilder.fromUriString(TOKEN_INFO_URL)
                    .queryParam("id_token", token)
                    .build()
                    .encode()
                    .toUri();
            tokenInfo = restClient.get().uri(uri).retrieve().body(TokenInfo.class);
        } catch (RestClientResponseException e) {
            throw new ForbiddenException("유효하지 않은 Pub/Sub 인증 토큰입니다.", e);
        }

        if(tokenInfo == null) {
            throw new ForbiddenException("Pub/Sub 인증 토큰 정보가 없습니다.");
        }

        if(!properties.getAudience().equals(tokenInfo.audience())) {
            throw new ForbiddenException("Pub/Sub 인증 토큰의 audience가 일치하지 않습니다.");
        }

        if(!properties.getServiceAccountEmail().equalsIgnoreCase(tokenInfo.email())) {
            throw new ForbiddenException("Pub/Sub 인증 토큰의 email이 일치하지 않습니다.");
        }

        if(!"true".equalsIgnoreCase(tokenInfo.emailVerified())) {
            throw new ForbiddenException("Pub/Sub 인증 토큰의 email_verified가 true가 아닙니다.");
        }

        if(tokenInfo.expiration() == null || tokenInfo.expiration() <= Instant.now().getEpochSecond()) {
            throw new ForbiddenException("Pub/Sub 인증 토큰이 만료되었습니다.");
        }
    }

    public record TokenInfo(
            @JsonProperty("aud") String audience,
            String email,
            @JsonProperty("email_verified") String emailVerified,
            @JsonProperty("exp") Long expiration
    ) {
    }
}
