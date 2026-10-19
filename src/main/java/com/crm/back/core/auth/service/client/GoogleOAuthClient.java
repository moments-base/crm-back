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

@Slf4j
@Component
@RequiredArgsConstructor
public class GoogleOAuthClient {

    @Value("${oauth2.google.client-id}")
    private String clientId;

    @Value("${oauth2.google.client-secret}")
    private String clientSecret;

    @Value("${oauth2.google.redirect-uri}")
    private String defaultRedirectUri;

    private final GoogleAuthFeignClient googleAuthFeignClient;
    private final GoogleUserFeignClient googleUserFeignClient;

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
            log.error("Google 토큰 요청 실패 (Feign): HTTP {} - {}", e.status(), e.contentUTF8());
            throw new OAuthException("Google 인가 코드로 토큰을 발급받지 못했습니다: " + e.contentUTF8());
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
            log.error("Google 사용자 정보 요청 실패 (Feign): HTTP {} - {}", e.status(), e.contentUTF8());
            throw new OAuthException("Google 사용자 정보 조회에 실패했습니다: " + e.contentUTF8());
        } catch (OAuthException e) {
            throw e;
        } catch (Exception e) {
            log.error("Google 사용자 정보 통신 에러: ", e);
            throw new OAuthException("Google OAuth 사용자 정보 요청 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
}
