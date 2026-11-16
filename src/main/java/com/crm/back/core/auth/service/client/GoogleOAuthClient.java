package com.crm.back.core.auth.service.client;

import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.auth.controller.dto.GoogleTokenResponse;
import com.crm.back.core.auth.controller.dto.GoogleUserInfo;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Component
@RequiredArgsConstructor
public class GoogleOAuthClient {

    public static final String GMAIL_SEND_SCOPE = "https://www.googleapis.com/auth/gmail.send";
    private static final String GMAIL_AUTH_SCOPES = "openid email profile " + GMAIL_SEND_SCOPE;

    @Value("${oauth2.google.client-id}")
    private String clientId;

    @Value("${oauth2.google.client-secret}")
    private String clientSecret;

    @Value("${oauth2.google.redirect-uri}")
    private String defaultRedirectUri;

    @Value("${oauth2.google.gmail-redirect-uri}")
    private String gmailRedirectUri;

    private final GoogleAuthFeignClient googleAuthFeignClient;
    private final GoogleUserFeignClient googleUserFeignClient;

    public String createGmailAuthorizationUrl(String state) {
        return UriComponentsBuilder.fromUriString("https://accounts.google.com/o/oauth2/v2/auth")
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", gmailRedirectUri)
                .queryParam("response_type", "code")
                .queryParam("scope", GMAIL_AUTH_SCOPES)
                .queryParam("access_type", "offline")
                .queryParam("include_granted_scopes", "true")
                .queryParam("prompt", "consent select_account")
                .queryParam("state", state)
                .build()
                .encode()
                .toUriString();
    }

    public GoogleTokenResponse getGmailToken(String code) {
        return getGoogleToken(code, gmailRedirectUri);
    }

    public GoogleTokenResponse refreshGoogleToken(String refreshToken) {
        try {
            MultiValueMap<String, String> formParams = new LinkedMultiValueMap<>();
            formParams.add("client_id", clientId);
            formParams.add("client_secret", clientSecret);
            formParams.add("refresh_token", refreshToken);
            formParams.add("grant_type", "refresh_token");

            GoogleTokenResponse response = googleAuthFeignClient.getToken(formParams);
            if (response == null || response.getAccessToken() == null) {
                throw new OAuthException("Google Access Token 갱신 응답이 유효하지 않습니다.");
            }
            return response;
        } catch (FeignException e) {
            log.error("Google Access Token 갱신 실패: HTTP {}", e.status());
            throw new OAuthException("Gmail 인증이 만료되었습니다. Gmail을 다시 연동해 주세요.", e);
        }
    }

    public GoogleTokenResponse getGoogleToken(String code, String redirectUri) {
        String effectiveRedirectUri = (redirectUri != null && !redirectUri.isBlank())
                ? redirectUri
                : defaultRedirectUri;

        try {
            MultiValueMap<String, String> formParams = new LinkedMultiValueMap<>();
            formParams.add("code", code);
            formParams.add("client_id", clientId);
            formParams.add("client_secret", clientSecret);
            formParams.add("redirect_uri", effectiveRedirectUri);
            formParams.add("grant_type", "authorization_code");

            GoogleTokenResponse response = googleAuthFeignClient.getToken(formParams);

            if (response == null || response.getAccessToken() == null) {
                throw new OAuthException("Google 토큰 응답이 유효하지 않습니다.");
            }
            return response;
        } catch (FeignException e) {
            log.error("Google 토큰 요청 실패 (Feign): HTTP {}", e.status());
            throw new OAuthException("Google 인가 코드로 토큰을 발급받지 못했습니다.");
        } catch (OAuthException e) {
            throw e;
        } catch (Exception e) {
            log.error("Google 토큰 요청 통신 에러: ", e);
            throw new OAuthException("Google OAuth 인증 서버와 통신 중 오류가 발생했습니다: " + e.getMessage());
        }
    }

    public GoogleUserInfo getGoogleUserInfo(String accessToken) {
        try {
            GoogleUserInfo userInfo = googleUserFeignClient.getUserInfo("Bearer " + accessToken);

            if (userInfo == null || userInfo.getEmail() == null) {
                throw new OAuthException("Google 사용자 프로필 정보를 불러올 수 없습니다.");
            }
            return userInfo;
        } catch (FeignException e) {
            log.error("Google 사용자 정보 요청 실패 (Feign): HTTP {}", e.status());
            throw new OAuthException("Google 사용자 정보 조회에 실패했습니다.");
        } catch (OAuthException e) {
            throw e;
        } catch (Exception e) {
            log.error("Google 사용자 정보 통신 에러: ", e);
            throw new OAuthException("Google OAuth 사용자 정보 요청 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
}
