package com.crm.back.core.auth.service;

import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.auth.adapter.AuthCommandAdapter;
import com.crm.back.core.auth.adapter.GmailCommandAdapter;
import com.crm.back.core.auth.controller.dto.AuthResult;
import com.crm.back.core.auth.controller.dto.GmailAuthorizationUrlResponse;
import com.crm.back.core.auth.controller.dto.GmailConnectRequest;
import com.crm.back.core.auth.controller.dto.GoogleTokenResponse;
import com.crm.back.core.auth.controller.dto.GoogleUserInfo;
import com.crm.back.core.auth.controller.dto.UserResponse;
import com.crm.back.core.auth.service.client.GoogleOAuthClient;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.secret.jwt.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GmailAuthService {

    private final GoogleOAuthClient googleOAuthClient;
    private final JwtProvider jwtProvider;
    private final AuthCommandAdapter authCommandAdapter;
    private final GmailCommandAdapter gmailCommandAdapter;

    public GmailAuthorizationUrlResponse getAuthorizationUrl() {
        String state = jwtProvider.generateGmailOAuthState();
        String authorizationUrl = googleOAuthClient.createGmailAuthorizationUrl(state);

        return GmailAuthorizationUrlResponse.builder()
                .authorizationUrl(authorizationUrl)
                .build();
    }

    @Transactional
    public AuthResult connect(GmailConnectRequest request) {
        jwtProvider.validateGmailOAuthState(request.state());
        GoogleTokenResponse tokenResponse = googleOAuthClient.getGmailToken(request.code());

        if (!hasGmailSendScope(tokenResponse.getScope())) {
            throw new OAuthException("Gmail 메일 전송 권한이 승인되지 않았습니다.");
        }

        GoogleUserInfo userInfo = googleOAuthClient.getGoogleUserInfo(tokenResponse.getAccessToken());
        Member member = authCommandAdapter.findOrCreateMember(userInfo);
        gmailCommandAdapter.saveOrUpdate(member, tokenResponse);
        return createAuthResult(member);
    }

    private boolean hasGmailSendScope(String scope) {
        if (scope == null || scope.isBlank()) {
            return false;
        }
        return Arrays.stream(scope.split("\\s+"))
                .anyMatch(GoogleOAuthClient.GMAIL_SEND_SCOPE::equals);
    }

    private AuthResult createAuthResult(Member member) {
        String accessToken = jwtProvider.generateAccessToken(member);
        String refreshToken = jwtProvider.generateRefreshToken(member);
        LocalDateTime expiryDate = LocalDateTime.now()
                .plusSeconds(jwtProvider.getRefreshTokenExpiration() / 1000);
        authCommandAdapter.saveOrUpdateRefreshToken(member, refreshToken, expiryDate);

        return AuthResult.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .user(UserResponse.from(member))
                .build();
    }
}
