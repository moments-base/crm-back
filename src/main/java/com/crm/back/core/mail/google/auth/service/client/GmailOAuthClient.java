package com.crm.back.core.mail.google.auth.service.client;

import com.crm.back.config.annotation.Client;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import feign.FeignException;

import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.mail.google.auth.config.GmailOAuthProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Client
@RequiredArgsConstructor 
public class GmailOAuthClient {

    private final GmailOAuthProperties properties;
    private final GmailOAuthFeignClient oauthFeignClient;
    private final GmailUserInfoFeignClient userInfoFeignClient;

    public TokenPayload exchangeAuthorizationCode(String code, String redirectUri) {
        properties.validate();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("code", code);
        form.add("client_id", properties.getClientId());
        form.add("client_secret", properties.getClientSecret());
        form.add("redirect_uri", redirectUri);
        form.add("grant_type", "authorization_code");
        return requestToken(form);
    }

    public TokenPayload refreshAccessToken(String refreshToken) {
        properties.validate();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("refresh_token", refreshToken);
        form.add("client_id", properties.getClientId());
        form.add("client_secret", properties.getClientSecret());
        form.add("grant_type", "refresh_token");
        return requestToken(form);
    }

    public Profile getProfile(String accessToken) {
        try {
            Profile profile = userInfoFeignClient.getProfile(bearer(accessToken));
            if (profile == null || profile.emailAddress() == null || profile.emailAddress().isBlank()) {
                throw new OAuthException("Gmail 계정 정보를 확인할 수 없습니다.");
            }
            return profile;
        } catch (FeignException e) {
            throw googleError("Gmail 계정 조회", e);
        }
    }

    public void revokeToken(String token) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("token", token);
        try {
            oauthFeignClient.revokeToken(form);
        } catch (FeignException e) {
            throw googleError("Google OAuth 토큰 폐기", e);
        }
    }

    private TokenPayload requestToken(MultiValueMap<String, String> form) {
        try {
            TokenPayload response = oauthFeignClient.requestToken(form);
            if (response == null || response.accessToken() == null || response.accessToken().isBlank()) {
                throw new OAuthException("Google이 유효한 액세스 토큰을 반환하지 않았습니다.");
            }
            return response;
        } catch (FeignException e) {
            throw googleError("Google OAuth 토큰 요청", e);
        }
    }

    private String bearer(String accessToken) {
        return "Bearer " + accessToken;
    }

    private OAuthException googleError(String operation, FeignException e) {
        log.warn(
                "{} failed: HTTP {}, body={}",
                operation,
                e.status(),
                e.contentUTF8()
        );
        return new OAuthException(operation + "에 실패했습니다. (HTTP " + e.status() + ")");
    }

    public record TokenPayload(
            @JsonProperty("access_token") String accessToken,
            @JsonProperty("expires_in") Integer expiresIn,
            @JsonProperty("refresh_token") String refreshToken,
            String scope,
            @JsonProperty("token_type") String tokenType
    ) {
    }

    public record Profile(
            @JsonProperty("email") String emailAddress,
            @JsonProperty("email_verified") Boolean emailVerified
    ) {
    }

}
