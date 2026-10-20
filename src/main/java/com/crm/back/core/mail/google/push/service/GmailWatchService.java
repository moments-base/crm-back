package com.crm.back.core.mail.google.push.service;

import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService.AccessCredential;
import com.crm.back.core.mail.google.push.config.GmailPushProperties;
import com.crm.back.core.mail.google.push.service.client.GmailWatchClient;
import com.crm.back.core.mail.google.push.service.client.GmailWatchClient.WatchResponse;
import com.crm.back.data.entity.mail.GmailOAuthConnection;
import com.crm.back.data.repository.mail.GmailOAuthConnectionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class GmailWatchService {

    private final GmailPushProperties properties;
    private final GmailWatchClient watchClient;
    private final GmailAccessTokenService accessTokenService;
    private final GmailOAuthConnectionRepository connectionRepository;

    public void register(UUID teamMemberId) {
        if (!properties.enabled()) {
            return;
        }
        AccessCredential credential = accessTokenService.getValidCredential(teamMemberId);
        GmailOAuthConnection connection = connectionRepository.findByTeamMemberId(teamMemberId)
                .orElseThrow(() -> new OAuthException("연결된 Gmail 계정이 없습니다."));
        register(connection, credential.accessToken());
    }

    public void register(GmailOAuthConnection connection, String accessToken) {
        if (!properties.enabled()) {
            return;
        }
        properties.validate();
        WatchResponse response = watchClient.watchInbox(accessToken, properties.topicName());
        connection.updateWatch(response.historyId(), expiration(response.expiration()));
        connectionRepository.save(connection);
    }

    public void stop(UUID teamMemberId) {
        if (!properties.enabled()) {
            return;
        }
        AccessCredential credential = accessTokenService.getValidCredential(teamMemberId);
        watchClient.stop(credential.accessToken());
    }

    @Scheduled(cron = "${gmail.push.renew-cron:0 0 3 * * *}")
    public void renewExpiringWatches() {
        if (!properties.enabled()) {
            return;
        }
        LocalDateTime expiresBefore = LocalDateTime.now().plusDays(1);
        for (UUID teamMemberId : connectionRepository.findTeamMemberIdsRequiringWatchRenewal(expiresBefore)) {
            try {
                register(teamMemberId);
            } catch (RuntimeException e) {
                log.warn(
                        "Gmail watch renewal failed for team member {}: {}",
                        teamMemberId,
                        e.getMessage()
                );
            }
        }
    }

    private LocalDateTime expiration(String epochMillis) {
        try {
            return LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(Long.parseLong(epochMillis)),
                    ZoneId.systemDefault()
            );
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Gmail watch 만료 시간이 올바르지 않습니다.", e);
        }
    }
}
