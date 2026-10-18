package com.crm.back.core.mail.google.push.service;

import java.io.IOException;
import java.util.Base64;

import org.springframework.stereotype.Service;

import com.crm.back.core.mail.google.push.dto.GmailPubSubPushRequest;
import com.crm.back.core.mail.google.push.dto.GmailPushNotification;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GmailPubSubNotificationService {

    private final ObjectMapper objectMapper;

    public GmailPushNotification decode(GmailPubSubPushRequest request) {
        if (request == null || request.message() == null || request.message().data() == null) {
            throw new IllegalArgumentException("Pub/Sub 메시지 데이터가 없습니다.");
        }

        try {
            byte[] decoded = Base64.getUrlDecoder().decode(request.message().data());
            GmailPushNotification notification = objectMapper.readValue(
                    decoded,
                    GmailPushNotification.class
            );
            validate(notification);
            return notification;
        } catch (IllegalArgumentException | IOException e) {
            throw new IllegalArgumentException("Gmail Push 알림을 해석할 수 없습니다.", e);
        }
    }

    private void validate(GmailPushNotification notification) {
        if (notification == null
                || notification.emailAddress() == null
                || notification.emailAddress().isBlank()
                || notification.historyId() == null
                || notification.historyId().isBlank()) {
            throw new IllegalArgumentException("Gmail Push 알림 데이터가 올바르지 않습니다.");
        }
    }
}
