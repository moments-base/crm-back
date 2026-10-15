package com.crm.back.core.mail.google.auth.client;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.mail.google.auth.config.GmailOAuthProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor 
public class GmailOAuthClient {

    private static final String TOKEN_ENDPOINT = "https://oauth2.googleapis.com/token";
    private static final String REVOCATION_ENDPOINT = "https://oauth2.googleapis.com/revoke";
    private static final String USER_INFO_ENDPOINT = "https://openidconnect.googleapis.com/v1/userinfo";
    private final GmailOAuthProperties properties;
    private final RestClient restClient;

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
            Profile profile = restClient.get()
                    .uri(USER_INFO_ENDPOINT)
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve()
                    .body(Profile.class);
            if (profile == null || profile.emailAddress() == null || profile.emailAddress().isBlank()) {
                throw new OAuthException("Gmail 계정 정보를 확인할 수 없습니다.");
            }
            return profile;
        } catch (RestClientResponseException e) {
            throw googleError("Gmail 계정 조회", e);
        }
    }

    public void revokeToken(String token) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("token", token);
        try {
            restClient.post()
                    .uri(REVOCATION_ENDPOINT)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            throw googleError("Google OAuth 토큰 폐기", e);
        }
    }

    private TokenPayload requestToken(MultiValueMap<String, String> form) {
        try {
            TokenPayload response = restClient.post()
                    .uri(TOKEN_ENDPOINT)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(TokenPayload.class);
            if (response == null || response.accessToken() == null || response.accessToken().isBlank()) {
                throw new OAuthException("Google이 유효한 액세스 토큰을 반환하지 않았습니다.");
            }
            return response;
        } catch (RestClientResponseException e) {
            throw googleError("Google OAuth 토큰 요청", e);
        }
    }

    private OAuthException googleError(String operation, RestClientResponseException e) {
        log.warn(
                "{} failed: HTTP {}, body={}",
                operation,
                e.getStatusCode().value(),
                e.getResponseBodyAsString()
        );
        return new OAuthException(operation + "에 실패했습니다. (HTTP " + e.getStatusCode().value() + ")");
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
