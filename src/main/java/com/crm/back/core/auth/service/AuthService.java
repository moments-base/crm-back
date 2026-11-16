package com.crm.back.core.auth.service;

import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.core.auth.adapter.AuthCommandAdapter;
import com.crm.back.core.auth.adapter.AuthQueryAdapter;
import com.crm.back.core.auth.controller.dto.AuthResult;
import com.crm.back.core.auth.controller.dto.GoogleTokenResponse;
import com.crm.back.core.auth.controller.dto.GoogleUserInfo;
import com.crm.back.core.auth.controller.dto.UserResponse;
import com.crm.back.core.auth.controller.dto.UserUpdateRequest;
import com.crm.back.core.auth.service.client.GoogleOAuthClient;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.basic.RefreshToken;
import com.crm.back.secret.jwt.JwtProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final GoogleOAuthClient googleOAuthClient;
    private final JwtProvider jwtProvider;

    private final AuthCommandAdapter authCommandAdapter;
    private final AuthQueryAdapter authQueryAdapter;

    @Transactional
    public AuthResult loginWithGoogle(String code, String redirectUri) {
        log.info("Google 소셜 로그인 진행 중 (인가 코드 수신)");
        GoogleTokenResponse tokenResponse = googleOAuthClient.getGoogleToken(code, redirectUri);
        GoogleUserInfo userInfo = googleOAuthClient.getGoogleUserInfo(tokenResponse.getAccessToken());
        Member member = authCommandAdapter.findOrCreateMember(userInfo);

        log.info("Google 로그인 성공 - 회원: {} ({})", member.getName(), member.getEmail());
        return createAuthResult(member);
    }

    @Transactional
    public AuthResult refreshToken(String refreshTokenValue) {
        jwtProvider.validRefreshToken(refreshTokenValue);
        RefreshToken refreshToken = authQueryAdapter.findRefreshToken(refreshTokenValue);

        if (refreshToken.isExpired()) {
            authCommandAdapter.expired(refreshToken);
            throw new ForbiddenException("만료된 Refresh Token입니다. 다시 로그인해 주세요.");
        }

        Member member = refreshToken.getMember();

        String newAccessToken = jwtProvider.generateAccessToken(member);
        String newRefreshToken = jwtProvider.generateRefreshToken(member);

        LocalDateTime newExpiry = LocalDateTime.now().plusSeconds(jwtProvider.getRefreshTokenExpiration() / 1000);
        refreshToken.updateToken(newRefreshToken, newExpiry);

        return AuthResult.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .user(UserResponse.from(member))
                .build();
    }

    @Transactional
    public void logout(String refreshTokenValue) {
        if (refreshTokenValue != null && !refreshTokenValue.isBlank()) {
            authCommandAdapter.logout(refreshTokenValue);
        }
    }

    public UserResponse getCurrentUser(UUID memberId) {
        return UserResponse.from(authQueryAdapter.findMember(memberId));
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

    @Transactional
    public UserResponse updateCurrentUser(UUID memberId, UserUpdateRequest request) {
        Member member = authQueryAdapter.findMember(memberId);
        member.updateProfile(request.name(), request.picture());
        return UserResponse.from(member);
    }

    @Transactional
    public void deleteCurrentUser(UUID memberId) {
        Member member = authQueryAdapter.findMember(memberId);
        authCommandAdapter.deleteMember(member);
    }
}
