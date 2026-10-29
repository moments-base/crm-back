package com.crm.back.core.auth.adapter;

import com.crm.back.config.annotation.CommandAdapter;
import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.auth.controller.dto.GoogleUserInfo;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.basic.RefreshToken;
import com.crm.back.data.entity.basic.Role;
import com.crm.back.data.entity.team.Team;
import com.crm.back.data.repository.basic.MemberRepository;
import com.crm.back.data.repository.basic.RefreshTokenRepository;
import com.crm.back.data.repository.team.TeamRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@CommandAdapter
@RequiredArgsConstructor
public class AuthCommandAdapter {

    private final MemberRepository memberRepository;
    private final TeamRepository teamRepository;

    private final RefreshTokenRepository refreshTokenRepository;

    public void expired(RefreshToken refreshToken) {
        refreshTokenRepository.delete(refreshToken);
    }

    public void logout(String refreshTokenValue) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenValue)
                .orElseThrow(() -> new OAuthException("일치하는 Refresh Token을 찾을 수 없습니다. 다시 로그인해 주세요."));
        refreshTokenRepository.delete(refreshToken);
    }

    public void saveOrUpdateRefreshToken(Member member, String refreshToken, LocalDateTime expiryDate) {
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

    public Member findOrCreateMember(GoogleUserInfo userInfo) {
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

    private void createDefaultTeamForMember(Member member) {
        Team defaultTeam = Team.builder()
                .name(member.getName() + "의 기본 팀")
                .build();

        defaultTeam.settingDefaultUsagePass();
        defaultTeam.addMember(member);
        teamRepository.save(defaultTeam);
    }
}
