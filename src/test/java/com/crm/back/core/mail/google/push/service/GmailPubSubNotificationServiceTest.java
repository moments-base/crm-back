package com.crm.back.core.mail.google.push.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.Test;

import com.crm.back.core.mail.google.push.dto.GmailPubSubPushRequest;
import com.crm.back.core.mail.google.push.dto.GmailPubSubPushRequest.Message;
import com.crm.back.core.mail.google.push.dto.GmailPushNotification;
import com.fasterxml.jackson.databind.ObjectMapper;

class GmailPubSubNotificationServiceTest {

    private final GmailPubSubNotificationService service =
            new GmailPubSubNotificationService(new ObjectMapper());

    @Test
    void decodesNotification() {
        String json = "{\"emailAddress\":\"sender@gmail.com\",\"historyId\":\"123\"}";
        String data = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(json.getBytes(StandardCharsets.UTF_8));

        GmailPushNotification notification = service.decode(
                new GmailPubSubPushRequest(new Message(data, "message-id", null), "subscription")
        );

        assertEquals("sender@gmail.com", notification.emailAddress());
        assertEquals("123", notification.historyId());
    }

    @Test
    void rejectsMissingMessageData() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.decode(new GmailPubSubPushRequest(null, "subscription"))
        );
    }
}
