package com.crm.back.core.mail.google.push.service;

import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService.AccessCredential;
import com.crm.back.core.mail.google.push.security.GmailPubSubTokenVerifier;
import com.crm.back.core.mail.google.push.service.GmailHistoryService.HistoryChanges;
import com.crm.back.core.mail.google.push.service.model.GmailPushNotification;
import com.crm.back.core.mail.google.send.service.GmailReplyService;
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
    private final GmailReplyService replyService;

    public void receive(String authorizationHeader, String encodedNotification) {
        tokenVerifier.verify(authorizationHeader);
        GmailPushNotification notification = decode(encodedNotification);

        connectionRepository.findByGoogleEmailIgnoreCase(notification.emailAddress())
                .ifPresentOrElse(
                        connection -> process(connection, notification),
                        () -> log.info(
                                "Ignoring Gmail push for disconnected account: {}",
                                notification.emailAddress()
                        )
                );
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

        UUID memberId = connection.getMember().getId();
        AccessCredential credential = accessTokenService.getValidCredential(memberId);
        HistoryChanges changes = historyService.getMessageChanges(
                credential.accessToken(),
                previousHistoryId
        );

        uniqueThreadIds(changes).forEach(threadId -> replyService.synchronizeThread(
                memberId,
                threadId,
                credential.accessToken(),
                credential.email()
        ));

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

    private Set<String> uniqueThreadIds(HistoryChanges changes) {
        Set<String> threadIds = new LinkedHashSet<>();
        changes.messages().stream()
                .map(GmailHistoryService.MessageReference::threadId)
                .filter(threadId -> threadId != null && !threadId.isBlank())
                .forEach(threadIds::add);
        return threadIds;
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
