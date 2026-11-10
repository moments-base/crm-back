package com.crm.back.core.auth.adapter;

import com.crm.back.config.annotation.QueryAdapter;
import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.config.exception.OAuthException;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.basic.RefreshToken;
import com.crm.back.data.repository.basic.MemberRepository;
import com.crm.back.data.repository.basic.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@QueryAdapter
@RequiredArgsConstructor
public class AuthQueryAdapter {

    private final RefreshTokenRepository refreshTokenRepository;
    private final MemberRepository memberRepository;

    public Member findMember(UUID memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다."));
    }

    public RefreshToken findRefreshToken(String refreshTokenValue) {
        return refreshTokenRepository.findByToken(refreshTokenValue)
                .orElseThrow(() -> new OAuthException("일치하는 Refresh Token을 찾을 수 없습니다. 다시 로그인해 주세요."));
    }
}
