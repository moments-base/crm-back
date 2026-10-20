package com.crm.back.core.mail.google.push.service;

import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService.AccessCredential;
import com.crm.back.core.mail.google.push.security.GmailPubSubTokenVerifier;
import com.crm.back.core.mail.google.push.service.GmailHistoryService.HistoryChanges;
import com.crm.back.core.mail.google.push.service.client.GmailMessageClient;
import com.crm.back.core.mail.google.push.service.client.GmailMessageClient.ReceivedMessage;
import com.crm.back.core.mail.google.push.service.model.GmailPushNotification;
import com.crm.back.data.entity.mail.GmailOAuthConnection;
import com.crm.back.data.repository.mail.GmailOAuthConnectionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class GmailPushService {

    private final GmailPubSubTokenVerifier tokenVerifier;
    private final ObjectMapper objectMapper;
    private final GmailOAuthConnectionRepository connectionRepository;
    private final GmailAccessTokenService accessTokenService;
    private final GmailHistoryService historyService;
    private final GmailMessageClient messageClient;
    private final GmailIncomingMessageService incomingMessageService;

    public void receive(String authorizationHeader, String encodedNotification) {
        tokenVerifier.verify(authorizationHeader);
        GmailPushNotification notification = decode(encodedNotification);

        var connections = connectionRepository.findAllByGoogleEmailIgnoreCase(
                notification.emailAddress()
        );
        if (connections.isEmpty()) {
            log.info(
                    "Ignoring Gmail push for disconnected account: {}",
                    notification.emailAddress()
            );
            return;
        }
        connections.forEach(connection -> process(connection, notification));
    }

    private void process(
            GmailOAuthConnection connection,
            GmailPushNotification notification
    ) {
        String previousHistoryId = connection.getGmailHistoryId();

        if (previousHistoryId == null || previousHistoryId.isBlank()) {
            saveHistoryId(connection, notification.historyId());
            return;
        }
        if (compareHistoryIds(previousHistoryId, notification.historyId()) >= 0) {
            return;
        }

        UUID teamMemberId = connection.getTeamMember().getId();
        AccessCredential credential = accessTokenService.getValidCredential(teamMemberId);
        HistoryChanges changes = historyService.getMessageChanges(
                credential.accessToken(),
                previousHistoryId
        );

        uniqueMessageIds(changes).forEach(messageId -> {
            ReceivedMessage message = messageClient.getMessage(
                    credential.accessToken(),
                    messageId
            );
            boolean saved = incomingMessageService.save(connection.getTeamMember(), message);
            log.info(
                    "Received Gmail message: account={}, messageId={}, threadId={}, saved={}, "
                            + "from={}, subject={}, html={}, body={}",
                    credential.email(),
                    message.messageId(),
                    message.threadId(),
                    saved,
                    message.from(),
                    message.subject(),
                    message.html(),
                    message.body()
            );
        });

        saveHistoryId(
                connection,
                maxHistoryId(notification.historyId(), changes.historyId())
        );
    }

    private GmailPushNotification decode(String encodedNotification) {
        if (encodedNotification == null || encodedNotification.isBlank()) {
            throw new IllegalArgumentException("Pub/Sub 메시지 데이터가 없습니다.");
        }

        try {
            byte[] decoded = Base64.getUrlDecoder().decode(encodedNotification);
            GmailPushNotification notification = objectMapper.readValue(
                    decoded,
                    GmailPushNotification.class
            );
            notification.validate();
            return notification;
        } catch (IllegalArgumentException | IOException e) {
            throw new IllegalArgumentException("Gmail Push 알림을 해석할 수 없습니다.", e);
        }
    }

    private Set<String> uniqueMessageIds(HistoryChanges changes) {
        Set<String> messageIds = new LinkedHashSet<>();
        changes.messages().stream()
                .map(GmailHistoryService.MessageReference::id)
                .filter(messageId -> messageId != null && !messageId.isBlank())
                .forEach(messageIds::add);
        return messageIds;
    }

    private void saveHistoryId(GmailOAuthConnection connection, String historyId) {
        connection.updateHistoryId(historyId);
        connectionRepository.save(connection);
    }

    private int compareHistoryIds(String first, String second) {
        return parseHistoryId(first).compareTo(parseHistoryId(second));
    }

    private String maxHistoryId(String first, String second) {
        if (second == null || second.isBlank()) {
            return first;
        }
        return compareHistoryIds(first, second) >= 0 ? first : second;
    }

    private BigInteger parseHistoryId(String value) {
        try {
            return new BigInteger(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Gmail historyId가 올바르지 않습니다.", e);
        }
    }
}
