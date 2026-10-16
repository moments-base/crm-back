package com.crm.back.core.mail.google.push.service;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService.AccessCredential;
import com.crm.back.core.mail.google.push.client.GmailHistoryClient;
import com.crm.back.core.mail.google.push.client.GmailHistoryClient.HistoryChanges;
import com.crm.back.core.mail.google.push.client.GmailHistoryExpiredException;
import com.crm.back.core.mail.google.push.dto.GmailPubSubPushRequest;
import com.crm.back.core.mail.google.push.dto.GmailPushNotification;
import com.crm.back.core.mail.google.send.service.GmailReplyService;
import com.crm.back.data.entity.mail.GmailMessage;
import com.crm.back.data.entity.mail.GmailOAuthConnection;
import com.crm.back.data.repository.mail.GmailMessageRepository;
import com.crm.back.data.repository.mail.GmailOAuthConnectionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class GmailPushService {

    private final ObjectMapper objectMapper;
    private final GmailOAuthConnectionRepository connectionRepository;
    private final GmailMessageRepository messageRepository;
    private final GmailAccessTokenService accessTokenService;
    private final GmailHistoryClient historyClient;
    private final GmailReplyService replyService;

    @Transactional
    public void process(GmailPubSubPushRequest request) {
        GmailPushNotification notification = decode(request);
        GmailOAuthConnection connection = connectionRepository
                .findByGoogleEmailIgnoreCase(notification.emailAddress())
                .orElse(null);
        if (connection == null) {
            log.warn("Ignoring Gmail push for an unknown account: {}", notification.emailAddress());
            return;
        }

        String currentHistoryId = connection.getGmailHistoryId();
        if (currentHistoryId == null || currentHistoryId.isBlank()) {
            connection.updateHistoryId(notification.historyId());
            return;
        }
        if (compareHistoryIds(currentHistoryId, notification.historyId()) >= 0) {
            return;
        }

        UUID memberId = connection.getMember().getId();
        AccessCredential credential = accessTokenService.getValidCredential(memberId);
        try {
            HistoryChanges changes = historyClient.getMessageChanges(
                    credential.accessToken(),
                    currentHistoryId
            );
            synchronizeChangedThreads(memberId, changes);
            connection.updateHistoryId(maxHistoryId(notification.historyId(), changes.historyId()));
        } catch (GmailHistoryExpiredException e) {
            log.warn("Gmail history expired for member {}; running a full reconciliation", memberId);
            synchronizeAllTrackedThreads(memberId);
            connection.updateHistoryId(notification.historyId());
        }
    }

    private void synchronizeChangedThreads(UUID memberId, HistoryChanges changes) {
        Set<String> threadIds = new LinkedHashSet<>();
        changes.messages().stream()
                .map(GmailHistoryClient.MessageReference::threadId)
                .filter(threadId -> threadId != null && !threadId.isBlank())
                .forEach(threadIds::add);

        for (String threadId : threadIds) {
            messageRepository
                    .findByMemberIdAndThreadIdAndThreadRootIsNullAndDeletedFalse(memberId, threadId)
                    .ifPresent(root -> replyService.getConversation(memberId, root.getMessageId()));
        }
    }

    private void synchronizeAllTrackedThreads(UUID memberId) {
        messageRepository
                .findAllByMemberIdAndThreadRootIsNullAndDeletedFalseOrderByCreatedAtDesc(memberId)
                .stream()
                .map(GmailMessage::getMessageId)
                .forEach(messageId -> replyService.getConversation(memberId, messageId));
    }

    private GmailPushNotification decode(GmailPubSubPushRequest request) {
        if (request == null || request.message() == null || request.message().data() == null) {
            throw new IllegalArgumentException("Pub/Sub 메시지 데이터가 없습니다.");
        }
        try {
            byte[] decoded = Base64.getUrlDecoder().decode(request.message().data());
            GmailPushNotification notification = objectMapper.readValue(
                    decoded,
                    GmailPushNotification.class
            );
            if (notification.emailAddress() == null
                    || notification.emailAddress().isBlank()
                    || notification.historyId() == null
                    || notification.historyId().isBlank()) {
                throw new IllegalArgumentException("Gmail Push 알림 데이터가 올바르지 않습니다.");
            }
            return notification;
        } catch (IllegalArgumentException | IOException e) {
            throw new IllegalArgumentException("Gmail Push 알림을 해석할 수 없습니다.", e);
        }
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
