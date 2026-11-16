package com.crm.back.core.auth.adapter;

import com.crm.back.config.annotation.CommandAdapter;
import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.auth.controller.dto.GoogleTokenResponse;
import com.crm.back.data.entity.auth.GmailCredential;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.repository.auth.GmailCredentialRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.Optional;

@CommandAdapter
@RequiredArgsConstructor
public class GmailCommandAdapter {

    private final GmailCredentialRepository gmailCredentialRepository;

    public void saveOrUpdate(Member member, GoogleTokenResponse tokenResponse) {
        long expiresIn = Optional.ofNullable(tokenResponse.getExpiresIn())
                .orElse(3600);
        String tokenType = Optional.ofNullable(tokenResponse.getTokenType())
                .filter(value -> !value.isBlank())
                .orElse("Bearer");
        LocalDateTime expiresAt = LocalDateTime.now()
                .plusSeconds(expiresIn);

        gmailCredentialRepository.findByMemberId(member.getId())
                .ifPresentOrElse(
                        credential -> update(credential, tokenResponse, tokenType, expiresAt),
                        () -> create(member, tokenResponse, tokenType, expiresAt)
                );
    }

    public GmailCredential updateAccessToken(
            GmailCredential credential,
            GoogleTokenResponse tokenResponse
    ) {
        long expiresIn = Optional.ofNullable(tokenResponse.getExpiresIn())
                .orElse(3600);
        String tokenType = Optional.ofNullable(tokenResponse.getTokenType())
                .filter(value -> !value.isBlank())
                .orElse(credential.getTokenType());
        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(expiresIn);

        credential.update(
                tokenResponse.getAccessToken(),
                tokenResponse.getRefreshToken(),
                Optional.ofNullable(tokenResponse.getScope())
                        .filter(value -> !value.isBlank())
                        .orElse(credential.getScope()),
                tokenType,
                expiresAt
        );
        return gmailCredentialRepository.save(credential);
    }

    private void update(
            GmailCredential credential,
            GoogleTokenResponse tokenResponse,
            String tokenType,
            LocalDateTime expiresAt
    ) {
        if ((credential.getRefreshToken() == null || credential.getRefreshToken().isBlank())
                && (tokenResponse.getRefreshToken() == null || tokenResponse.getRefreshToken().isBlank())) {
            throw new OAuthException("Gmail 연동에 필요한 Refresh Token을 발급받지 못했습니다.");
        }

        credential.update(
                tokenResponse.getAccessToken(),
                tokenResponse.getRefreshToken(),
                tokenResponse.getScope(),
                tokenType,
                expiresAt
        );
    }

    private void create(
            Member member,
            GoogleTokenResponse tokenResponse,
            String tokenType,
            LocalDateTime expiresAt
    ) {
        if (tokenResponse.getRefreshToken() == null || tokenResponse.getRefreshToken().isBlank()) {
            throw new OAuthException("Gmail 연동에 필요한 Refresh Token을 발급받지 못했습니다.");
        }

        GmailCredential credential = GmailCredential.builder()
                .member(member)
                .accessToken(tokenResponse.getAccessToken())
                .refreshToken(tokenResponse.getRefreshToken())
                .scope(tokenResponse.getScope())
                .tokenType(tokenType)
                .expiresAt(expiresAt)
                .build();
        gmailCredentialRepository.save(credential);
    }
}
