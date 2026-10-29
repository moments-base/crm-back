package com.crm.back.core.auth.service;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.auth.controller.dto.AuthResult;
import com.crm.back.core.auth.controller.dto.GoogleTokenResponse;
import com.crm.back.core.auth.controller.dto.GoogleUserInfo;
import com.crm.back.core.auth.controller.dto.UserResponse;
import com.crm.back.core.auth.service.client.GoogleOAuthClient;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.basic.RefreshToken;
import com.crm.back.data.entity.basic.Role;
import com.crm.back.data.entity.team.Team;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.entity.team.TeamUsagePass;
import com.crm.back.data.repository.basic.MemberRepository;
import com.crm.back.data.repository.basic.RefreshTokenRepository;
import com.crm.back.data.repository.team.TeamMemberRepository;
import com.crm.back.data.repository.team.TeamRepository;
import com.crm.back.data.repository.team.TeamUsagePassRepository;
import com.crm.back.secret.jwt.JwtTokenProvider;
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
    private final JwtTokenProvider jwtTokenProvider;
    private final MemberRepository memberRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TeamUsagePassRepository teamUsagePassRepository;

    @Transactional
    public AuthResult loginWithGoogle(String code, String redirectUri) {
        log.info("Google 소셜 로그인 진행 중 (인가 코드 수신)");

        // 1. Google 인가 코드로 토큰 교환
        GoogleTokenResponse tokenResponse = googleOAuthClient.getGoogleToken(code, redirectUri);

        // 2. Google 액세스 토큰으로 사용자 프로필 조회
        GoogleUserInfo userInfo = googleOAuthClient.getGoogleUserInfo(tokenResponse.getAccessToken());

        // 3. 기존 회원 조회 또는 신규 회원 생성
        Member member = findOrCreateMember(userInfo);

        // 4. JWT Access Token & Refresh Token 생성
        String accessToken = jwtTokenProvider.generateAccessToken(member);
        String refreshToken = jwtTokenProvider.generateRefreshToken(member);

        // 5. DB에 Refresh Token 저장 (기존 토큰 갱신 또는 신규 등록)
        saveOrUpdateRefreshToken(member, refreshToken);

        log.info("Google 로그인 성공 - 회원: {} ({})", member.getName(), member.getEmail());
        return AuthResult.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .user(UserResponse.from(member))
                .build();
    }

    @Transactional
    public AuthResult refreshToken(String refreshTokenValue) {
        if (refreshTokenValue == null || refreshTokenValue.isBlank()) {
            throw new OAuthException("Refresh Token이 존재하지 않습니다.");
        }

        if (jwtTokenProvider.isTokenExpired(refreshTokenValue)) {
            throw new ForbiddenException("만료된 Refresh Token입니다. 다시 로그인해 주세요.");
        }

        if (!jwtTokenProvider.validateRefreshToken(refreshTokenValue)) {
            throw new OAuthException("유효하지 않거나 손상된 Refresh Token입니다.");
        }

        RefreshToken refreshTokenEntity = refreshTokenRepository.findByToken(refreshTokenValue)
                .orElseThrow(() -> new OAuthException("일치하는 Refresh Token을 찾을 수 없습니다. 다시 로그인해 주세요."));

        if (refreshTokenEntity.isExpired()) {
            refreshTokenRepository.delete(refreshTokenEntity);
            throw new ForbiddenException("만료된 Refresh Token입니다. 다시 로그인해 주세요.");
        }

        Member member = refreshTokenEntity.getMember();

        // 토큰 재발급 (Refresh Token 회전: Token Rotation)
        String newAccessToken = jwtTokenProvider.generateAccessToken(member);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(member);

        LocalDateTime newExpiry = LocalDateTime.now().plusSeconds(jwtTokenProvider.getRefreshTokenExpiration() / 1000);
        refreshTokenEntity.updateToken(newRefreshToken, newExpiry);

        log.info("토큰 재발급 성공 - 회원: {}", member.getEmail());
        return AuthResult.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .user(UserResponse.from(member))
                .build();
    }

    @Transactional
    public void logout(String refreshTokenValue) {
        if (refreshTokenValue != null && !refreshTokenValue.isBlank()) {
            refreshTokenRepository.findByToken(refreshTokenValue)
                    .ifPresent(refreshTokenRepository::delete);
            log.info("로그아웃 완료 - Refresh Token 삭제");
        }
    }

    public UserResponse getMemberById(UUID memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다. (ID: " + memberId + ")"));
        return UserResponse.from(member);
    }

    private Member findOrCreateMember(GoogleUserInfo userInfo) {
        return memberRepository.findByProviderAndProviderId("GOOGLE", userInfo.getSub())
                .orElseGet(() -> {
                    String name = (userInfo.getName() != null && !userInfo.getName().isBlank())
                            ? userInfo.getName()
                            : "Google User";

                    Member newMember = Member.builder()
                            .email(userInfo.getEmail())
                            .name(name)
                            .picture(userInfo.getPicture())
                            .provider("GOOGLE")
                            .providerId(userInfo.getSub())
                            .role(Role.ROLE_MEMBER)
                            .build();
                    Member savedMember = memberRepository.save(newMember);
                    createDefaultTeamForMember(savedMember);
                    return savedMember;
                });
    }

    public Team createDefaultTeamForMember(Member member) {
        Team defaultTeam = Team.builder()
                .name(member.getName() + "의 기본 팀")
                .build();
        Team savedTeam = teamRepository.save(defaultTeam);
        LocalDateTime trialStartedAt = LocalDateTime.now();
        teamUsagePassRepository.save(TeamUsagePass.builder()
                .team(savedTeam)
                .usableFrom(trialStartedAt)
                .usableUntil(trialStartedAt.plusDays(7))
                .trial(true)
                .build());

        TeamMember teamMember = TeamMember.builder()
                .member(member)
                .team(savedTeam)
                .build();
        teamMemberRepository.save(teamMember);

        log.info("회원 가입에 따른 기본 가상 팀 생성 완료 - Member: {}, Team: {}", member.getName(), savedTeam.getName());
        return savedTeam;
    }

    private void saveOrUpdateRefreshToken(Member member, String refreshToken) {
        LocalDateTime expiryDate = LocalDateTime.now().plusSeconds(jwtTokenProvider.getRefreshTokenExpiration() / 1000);

        RefreshToken refreshTokenEntity = refreshTokenRepository.findByMember(member)
                .map(existingToken -> {
                    existingToken.updateToken(refreshToken, expiryDate);
                    return existingToken;
                })
                .orElseGet(() -> RefreshToken.builder()
                        .member(member)
                        .token(refreshToken)
                        .expiryDate(expiryDate)
                        .build());

        refreshTokenRepository.save(refreshTokenEntity);
    }
}
