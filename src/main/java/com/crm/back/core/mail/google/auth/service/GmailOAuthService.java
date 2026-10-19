package com.crm.back.core.mail.google.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.mail.google.auth.service.client.GmailOAuthClient;
import com.crm.back.core.mail.google.auth.service.client.GmailOAuthClient.TokenPayload;
import com.crm.back.core.mail.google.auth.config.GmailOAuthProperties;
import com.crm.back.core.mail.google.auth.controller.dto.GmailOAuthResponse;
import com.crm.back.core.mail.google.auth.controller.handler.GmailTokenCipher;
import com.crm.back.core.mail.google.auth.service.GmailOAuthStateService.ConsumedState;
import com.crm.back.core.mail.google.push.service.GmailWatchService;
import com.crm.back.data.entity.mail.GmailOAuthConnection;
import com.crm.back.data.entity.mail.GmailOAuthState;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.repository.mail.GmailOAuthConnectionRepository;
import com.crm.back.data.repository.mail.GmailOAuthStateRepository;

@Slf4j
@Service
@RequiredArgsConstructor 
public class GmailOAuthService {

    private static final String AUTHORIZATION_ENDPOINT = "https://accounts.google.com/o/oauth2/v2/auth";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final GmailOAuthProperties properties;
    private final GmailOAuthClient googleClient;
    private final GmailTokenCipher tokenCipher;
    private final GmailTeamMemberService teamMemberService;
    private final GmailOAuthConnectionRepository connectionRepository;
    private final GmailOAuthStateRepository stateRepository;
    private final GmailOAuthStateService oauthStateService;
    private final GmailWatchService gmailWatchService;

    @Transactional
    public GmailOAuthResponse.AuthorizationUrl createAuthorizationUrl(UUID teamId, UUID memberId) {
        properties.validate();
        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);

        LocalDateTime now = LocalDateTime.now();
        stateRepository.deleteByExpiresAtBefore(now);

        String state = randomState();
        LocalDateTime expiresAt = now.plus(properties.getStateTtl());
        stateRepository.save(GmailOAuthState.builder()
                .team(teamMember.getTeam())
                .teamMember(teamMember)
                .stateHash(hashState(state))
                .createdAt(now)
                .expiresAt(expiresAt)
                .build());

        String authorizationUrl = UriComponentsBuilder.fromUriString(AUTHORIZATION_ENDPOINT)
                .queryParam("client_id", properties.getClientId())
                .queryParam("redirect_uri", properties.getRedirectUri())
                .queryParam("response_type", "code")
                .queryParam("scope", String.join(" ", properties.getScopes()))
                .queryParam("access_type", "offline")
                .queryParam("prompt", "consent")
                .queryParam("include_granted_scopes", "true")
                .queryParam("state", state)
                .build()
                .encode()
                .toUriString();

        return GmailOAuthResponse.AuthorizationUrl.builder()
                .authorizationUrl(authorizationUrl)
                .stateExpiresAt(expiresAt)
                .build();
    }

    @Transactional
    public GmailOAuthResponse.Connection connect(
            UUID teamId,
            UUID memberId,
            String code,
            String state
    ) {
        properties.validate();
        ConsumedState consumedState = oauthStateService.consume(hashState(state));
        if (consumedState.isExpired(LocalDateTime.now())) {
            throw new OAuthException("OAuth 요청이 만료되었습니다. 다시 연결해 주세요.");
        }
        if (!consumedState.teamId().equals(teamId)
                || !consumedState.memberId().equals(memberId)) {
            throw new OAuthException("OAuth 요청 사용자와 현재 로그인 사용자가 일치하지 않습니다.");
        }

        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        if (!consumedState.teamMemberId().equals(teamMember.getId())) {
            throw new OAuthException("OAuth 요청 팀 멤버와 현재 팀 멤버가 일치하지 않습니다.");
        }
        TokenPayload tokens = googleClient.exchangeAuthorizationCode(code, properties.getRedirectUri());
        GmailOAuthClient.Profile profile = googleClient.getProfile(tokens.accessToken());
        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(expiresIn(tokens));

        GmailOAuthConnection connection = connectionRepository.findByTeamMemberId(teamMember.getId())
                .map(existing -> reconnect(existing, profile, tokens, expiresAt))
                .orElseGet(() -> createConnection(teamMember, profile, tokens, expiresAt));
        GmailOAuthConnection saved = connectionRepository.save(connection);
        gmailWatchService.register(saved, tokens.accessToken());
        return toResponse(saved);
    }

    
    @Transactional(readOnly = true)
    public GmailOAuthResponse.Connection getConnection(UUID teamId, UUID memberId) {
        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        return connectionRepository.findByTeamMemberId(teamMember.getId())
                .map(this::toResponse)
                .orElseGet(GmailOAuthResponse.Connection::disconnected);
    }

    @Transactional
    public void disconnect(UUID teamId, UUID memberId) {
        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        connectionRepository.findByTeamMemberId(teamMember.getId()).ifPresent(connection -> {
            try {
                gmailWatchService.stop(teamMember.getId());
            } catch (RuntimeException e) {
                log.warn("Gmail watch stop failed during disconnect: {}", e.getMessage());
            }
            try {
                googleClient.revokeToken(tokenCipher.decrypt(connection.getRefreshTokenEncrypted()));
            } catch (OAuthException e) {
                log.warn("Google token revocation failed during Gmail disconnect: {}", e.getMessage());
            } finally {
                connectionRepository.delete(connection);
            }
        });
    }

    private GmailOAuthConnection createConnection(
            TeamMember teamMember,
            GmailOAuthClient.Profile profile,
            TokenPayload tokens,
            LocalDateTime expiresAt
    ) {
        if (tokens.refreshToken() == null || tokens.refreshToken().isBlank()) {
            throw new OAuthException("Google이 refresh token을 반환하지 않았습니다. 권한을 제거한 뒤 다시 연결해 주세요.");
        }
        return GmailOAuthConnection.builder()
                .team(teamMember.getTeam())
                .teamMember(teamMember)
                .googleEmail(profile.emailAddress())
                .accessTokenEncrypted(tokenCipher.encrypt(tokens.accessToken()))
                .refreshTokenEncrypted(tokenCipher.encrypt(tokens.refreshToken()))
                .accessTokenExpiresAt(expiresAt)
                .grantedScopes(tokens.scope())
                .build();
    }

    private GmailOAuthConnection reconnect(
            GmailOAuthConnection connection,
            GmailOAuthClient.Profile profile,
            TokenPayload tokens,
            LocalDateTime expiresAt
    ) {
        String encryptedRefreshToken = tokens.refreshToken() == null || tokens.refreshToken().isBlank()
                ? connection.getRefreshTokenEncrypted()
                : tokenCipher.encrypt(tokens.refreshToken());
        connection.reconnect(
                profile.emailAddress(),
                tokenCipher.encrypt(tokens.accessToken()),
                encryptedRefreshToken,
                expiresAt,
                tokens.scope()
        );
        return connection;
    }

    private GmailOAuthResponse.Connection toResponse(GmailOAuthConnection connection) {
        return GmailOAuthResponse.Connection.builder()
                .connected(true)
                .teamId(connection.getTeam().getId())
                .teamMemberId(connection.getTeamMember().getId())
                .email(connection.getGoogleEmail())
                .connectedAt(connection.getCreatedAt())
                .build();
    }

    private int expiresIn(TokenPayload tokens) {
        return tokens.expiresIn() == null || tokens.expiresIn() <= 0 ? 3600 : tokens.expiresIn();
    }

    private String randomState() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashState(String state) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(state.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256을 사용할 수 없습니다.", e);
        }
    }

}
