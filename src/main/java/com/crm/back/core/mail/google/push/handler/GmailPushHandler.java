package com.crm.back.core.mail.google.push.handler;

import java.math.BigInteger;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService.AccessCredential;
import com.crm.back.core.mail.google.push.dto.GmailPubSubPushRequest;
import com.crm.back.core.mail.google.push.dto.GmailPushNotification;
import com.crm.back.core.mail.google.push.service.GmailHistoryService;
import com.crm.back.core.mail.google.push.service.GmailHistoryService.HistoryChanges;
import com.crm.back.core.mail.google.push.service.GmailMessageLookupService;
import com.crm.back.core.mail.google.push.service.GmailPubSubNotificationService;
import com.crm.back.data.entity.mail.GmailOAuthConnection;
import com.crm.back.data.repository.mail.GmailOAuthConnectionRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class GmailPushHandler {

    private final GmailPubSubNotificationService notificationService;
    private final GmailOAuthConnectionRepository connectionRepository;
    private final GmailAccessTokenService accessTokenService;
    private final GmailHistoryService historyService;
    private final GmailMessageLookupService messageLookupService;

    public void handle(GmailPubSubPushRequest request) {
        GmailPushNotification notification = notificationService.decode(request);
        GmailOAuthConnection connection = connectionRepository
                .findByGoogleEmailIgnoreCase(notification.emailAddress())
                .orElse(null);
        if (connection == null) {
            return;
        }

        String startHistoryId = connection.getGmailHistoryId();
        if (startHistoryId == null || startHistoryId.isBlank()) {
            updateHistoryId(connection, notification.historyId());
            return;
        }
        if (compareHistoryIds(startHistoryId, notification.historyId()) >= 0) {
            return;
        }

        UUID memberId = connection.getMember().getId();
        AccessCredential credential = accessTokenService.getValidCredential(memberId);
        HistoryChanges changes = historyService.getMessageChanges(
                credential.accessToken(),
                startHistoryId
        );

        Set<String> messageIds = new LinkedHashSet<>();
        changes.messages().stream()
                .map(GmailHistoryService.MessageReference::id)
                .filter(messageId -> messageId != null && !messageId.isBlank())
                .forEach(messageIds::add);
        messageIds.forEach(messageId ->
                messageLookupService.getMessage(credential.accessToken(), messageId));

        updateHistoryId(
                connection,
                maxHistoryId(notification.historyId(), changes.historyId())
        );
    }

    private void updateHistoryId(GmailOAuthConnection connection, String historyId) {
        connection.updateHistoryId(historyId);
        connectionRepository.save(connection);
    }

    private int compareHistoryIds(String first, String second) {
        return historyId(first).compareTo(historyId(second));
    }

    private String maxHistoryId(String first, String second) {
        if (second == null || second.isBlank()) {
            return first;
        }
        return compareHistoryIds(first, second) >= 0 ? first : second;
    }

    private BigInteger historyId(String value) {
        try {
            return new BigInteger(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Gmail historyId가 올바르지 않습니다.", e);
        }
    }
}
