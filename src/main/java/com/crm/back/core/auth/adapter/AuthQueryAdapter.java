package com.crm.back.core.auth.adapter;

import com.crm.back.config.annotation.QueryAdapter;
import com.crm.back.config.exception.OAuthException;
import com.crm.back.data.entity.basic.RefreshToken;
import com.crm.back.data.repository.basic.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;

@QueryAdapter
@RequiredArgsConstructor
public class AuthQueryAdapter {

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshToken findRefreshToken(String refreshTokenValue) {
        return refreshTokenRepository.findByToken(refreshTokenValue)
                .orElseThrow(() -> new OAuthException("일치하는 Refresh Token을 찾을 수 없습니다. 다시 로그인해 주세요."));
    }
}
