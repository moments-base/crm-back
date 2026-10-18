package com.crm.back.core.mail.google.push.handler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService.AccessCredential;
import com.crm.back.core.mail.google.push.dto.GmailPubSubPushRequest;
import com.crm.back.core.mail.google.push.dto.GmailPushNotification;
import com.crm.back.core.mail.google.push.service.GmailHistoryService;
import com.crm.back.core.mail.google.push.service.GmailHistoryService.HistoryChanges;
import com.crm.back.core.mail.google.push.service.GmailHistoryService.MessageReference;
import com.crm.back.core.mail.google.push.service.GmailMessageLookupService;
import com.crm.back.core.mail.google.push.service.GmailPubSubNotificationService;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.mail.GmailOAuthConnection;
import com.crm.back.data.repository.mail.GmailOAuthConnectionRepository;

@ExtendWith(MockitoExtension.class)
class GmailPushHandlerTest {

    @Mock
    private GmailPubSubNotificationService notificationService;
    @Mock
    private GmailOAuthConnectionRepository connectionRepository;
    @Mock
    private GmailAccessTokenService accessTokenService;
    @Mock
    private GmailHistoryService historyService;
    @Mock
    private GmailMessageLookupService messageLookupService;

    private GmailPushHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GmailPushHandler(
                notificationService,
                connectionRepository,
                accessTokenService,
                historyService,
                messageLookupService
        );
    }

    @Test
    void decodesNotificationThenLooksUpHistoryAndMessages() {
        UUID memberId = UUID.randomUUID();
        GmailPubSubPushRequest request = new GmailPubSubPushRequest(null, "subscription");
        GmailPushNotification notification =
                new GmailPushNotification("sender@gmail.com", "200");
        GmailOAuthConnection connection = GmailOAuthConnection.builder()
                .member(Member.builder().id(memberId).build())
                .googleEmail("sender@gmail.com")
                .build();
        connection.updateHistoryId("100");

        when(notificationService.decode(request)).thenReturn(notification);
        when(connectionRepository.findByGoogleEmailIgnoreCase("sender@gmail.com"))
                .thenReturn(Optional.of(connection));
        when(accessTokenService.getValidCredential(memberId))
                .thenReturn(new AccessCredential("access-token", "sender@gmail.com"));
        when(historyService.getMessageChanges("access-token", "100"))
                .thenReturn(new HistoryChanges(
                        List.of(
                                new MessageReference("message-1", "thread-1"),
                                new MessageReference("message-2", "thread-1")
                        ),
                        "210"
                ));

        handler.handle(request);

        verify(messageLookupService).getMessage("access-token", "message-1");
        verify(messageLookupService).getMessage("access-token", "message-2");
        verify(connectionRepository).save(connection);
        assertEquals("210", connection.getGmailHistoryId());
    }
}
