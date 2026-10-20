package com.crm.back.core.mail.google.push.security;

import java.time.Instant;

import org.springframework.stereotype.Component;

import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.core.mail.google.push.config.GmailPushProperties;
import com.crm.back.core.mail.google.push.service.client.GmailPubSubTokenInfoFeignClient;
import com.crm.back.core.mail.google.push.service.client.GmailPubSubTokenInfoFeignClient.TokenInfo;

import feign.FeignException;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class GmailPubSubTokenVerifier {

    private static final String BEARER_PREFIX = "Bearer ";

    private final GmailPubSubTokenInfoFeignClient tokenInfoClient;
    private final GmailPushProperties properties;

    public void verify(String authorizationHeader) {
        properties.validate();

        String token = extractToken(authorizationHeader);
        TokenInfo tokenInfo = requestTokenInfo(token);

        if (tokenInfo == null) {
            throw new ForbiddenException("Pub/Sub 인증 토큰 정보를 조회할 수 없습니다.");
        }
        if (!properties.audience().equals(tokenInfo.audience())) {
            throw new ForbiddenException("Pub/Sub 인증 토큰의 audience가 일치하지 않습니다.");
        }
        if (!properties.serviceAccountEmail().equalsIgnoreCase(tokenInfo.email())) {
            throw new ForbiddenException("Pub/Sub 인증 토큰의 서비스 계정 이메일이 일치하지 않습니다.");
        }
        if (!"true".equalsIgnoreCase(tokenInfo.emailVerified())) {
            throw new ForbiddenException("Pub/Sub 인증 토큰의 이메일이 검증되지 않았습니다.");
        }
        if (tokenInfo.expiration() == null) {
            throw new ForbiddenException("Pub/Sub 인증 토큰에 만료 시간이 없습니다.");
        }
        if (tokenInfo.expiration() <= Instant.now().getEpochSecond()) {
            throw new ForbiddenException("Pub/Sub 인증 토큰이 만료되었습니다.");
        }
    }

    private String extractToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            throw new ForbiddenException("Pub/Sub 인증 토큰이 없습니다.");
        }

        String token = authorizationHeader.substring(BEARER_PREFIX.length()).trim();
        if (token.isBlank()) {
            throw new ForbiddenException("Pub/Sub 인증 토큰이 없습니다.");
        }
        return token;
    }

    private TokenInfo requestTokenInfo(String token) {
        try {
            return tokenInfoClient.getTokenInfo(token);
        } catch (FeignException e) {
            throw new ForbiddenException("유효하지 않은 Pub/Sub 인증 토큰입니다.", e);
        }
    }
}
