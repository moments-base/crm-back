package com.crm.back.core.mail.google.auth.service;

import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.mail.google.auth.controller.handler.GmailTokenCipher;
import com.crm.back.core.mail.google.auth.service.client.GmailOAuthClient;
import com.crm.back.core.mail.google.auth.service.client.GmailOAuthClient.TokenPayload;
import com.crm.back.data.entity.mail.GmailOAuthConnection;
import com.crm.back.data.repository.mail.GmailOAuthConnectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor 
public class GmailAccessTokenService {

    private final GmailOAuthConnectionRepository connectionRepository;
    private final GmailOAuthClient googleClient;
    private final GmailTokenCipher tokenCipher;

    @Transactional
    public AccessCredential getValidCredential(UUID teamMemberId) {
        GmailOAuthConnection connection = connectionRepository.findByTeamMemberId(teamMemberId)
                .orElseThrow(() -> new OAuthException("연결된 Gmail 계정이 없습니다."));

        if (connection.getAccessTokenExpiresAt().isAfter(LocalDateTime.now().plusMinutes(1))) {
            return new AccessCredential(
                    tokenCipher.decrypt(connection.getAccessTokenEncrypted()),
                    connection.getGoogleEmail()
            );
        }

        String refreshToken = tokenCipher.decrypt(connection.getRefreshTokenEncrypted());
        TokenPayload refreshed = googleClient.refreshAccessToken(refreshToken);
        int expiresIn = refreshed.expiresIn() == null || refreshed.expiresIn() <= 0
                ? 3600
                : refreshed.expiresIn();
        connection.refreshAccessToken(
                tokenCipher.encrypt(refreshed.accessToken()),
                LocalDateTime.now().plusSeconds(expiresIn),
                refreshed.scope()
        );

        return new AccessCredential(refreshed.accessToken(), connection.getGoogleEmail());
    }

    public record AccessCredential(String accessToken, String email) {
    }
}
