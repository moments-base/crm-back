package com.crm.back.core.mail.google.push.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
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
import com.crm.back.core.mail.google.push.client.GmailHistoryClient;
import com.crm.back.core.mail.google.push.client.GmailHistoryClient.HistoryChanges;
import com.crm.back.core.mail.google.push.client.GmailHistoryClient.MessageReference;
import com.crm.back.core.mail.google.push.client.GmailHistoryExpiredException;
import com.crm.back.core.mail.google.push.dto.GmailPubSubPushRequest;
import com.crm.back.core.mail.google.push.dto.GmailPubSubPushRequest.Message;
import com.crm.back.core.mail.google.send.service.GmailReplyService;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.mail.GmailMessage;
import com.crm.back.data.entity.mail.GmailOAuthConnection;
import com.crm.back.data.repository.mail.GmailMessageRepository;
import com.crm.back.data.repository.mail.GmailOAuthConnectionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class GmailPushServiceTest {

    @Mock
    private GmailOAuthConnectionRepository connectionRepository;
    @Mock
    private GmailMessageRepository messageRepository;
    @Mock
    private GmailAccessTokenService accessTokenService;
    @Mock
    private GmailHistoryClient historyClient;
    @Mock
    private GmailReplyService replyService;

    private GmailPushService service;

    @BeforeEach
    void setUp() {
        service = new GmailPushService(
                new ObjectMapper(),
                connectionRepository,
                messageRepository,
                accessTokenService,
                historyClient,
                replyService
        );
    }

    @Test
    void synchronizesOnlyTrackedThreadsAndAdvancesCheckpoint() {
        UUID memberId = UUID.randomUUID();
        GmailOAuthConnection connection = connection(memberId, "100");
        GmailMessage root = rootMessage(memberId, "tracked-thread");
        when(connectionRepository.findByGoogleEmailIgnoreCase("sender@gmail.com"))
                .thenReturn(Optional.of(connection));
        when(accessTokenService.getValidCredential(memberId))
                .thenReturn(new AccessCredential("access-token", "sender@gmail.com"));
        when(historyClient.getMessageChanges("access-token", "100"))
                .thenReturn(new HistoryChanges(
                        List.of(
                                new MessageReference("reply-id", "tracked-thread"),
                                new MessageReference("other-id", "untracked-thread")
                        ),
                        "210"
                ));
        when(messageRepository
                .findByMemberIdAndThreadIdAndThreadRootIsNullAndDeletedFalse(
                        memberId,
                        "tracked-thread"
                ))
                .thenReturn(Optional.of(root));
        when(messageRepository
                .findByMemberIdAndThreadIdAndThreadRootIsNullAndDeletedFalse(
                        memberId,
                        "untracked-thread"
                ))
                .thenReturn(Optional.empty());

        service.process(request("sender@gmail.com", "200"));

        verify(replyService).getConversation(memberId, root.getMessageId());
        assertEquals("210", connection.getGmailHistoryId());
    }

    @Test
    void ignoresDuplicateOrOlderNotification() {
        UUID memberId = UUID.randomUUID();
        GmailOAuthConnection connection = connection(memberId, "200");
        when(connectionRepository.findByGoogleEmailIgnoreCase("sender@gmail.com"))
                .thenReturn(Optional.of(connection));

        service.process(request("sender@gmail.com", "200"));

        verifyNoInteractions(accessTokenService, historyClient, messageRepository, replyService);
        verify(connectionRepository, never()).save(connection);
        assertEquals("200", connection.getGmailHistoryId());
    }

    @Test
    void initializesMissingCheckpointWithoutRequestingHistory() {
        UUID memberId = UUID.randomUUID();
        GmailOAuthConnection connection = connection(memberId, null);
        when(connectionRepository.findByGoogleEmailIgnoreCase("sender@gmail.com"))
                .thenReturn(Optional.of(connection));

        service.process(request("sender@gmail.com", "300"));

        assertEquals("300", connection.getGmailHistoryId());
        verifyNoInteractions(accessTokenService, historyClient, messageRepository, replyService);
    }

    @Test
    void reconcilesAllTrackedThreadsWhenHistoryCheckpointExpired() {
        UUID memberId = UUID.randomUUID();
        GmailOAuthConnection connection = connection(memberId, "100");
        GmailMessage root = rootMessage(memberId, "tracked-thread");
        when(connectionRepository.findByGoogleEmailIgnoreCase("sender@gmail.com"))
                .thenReturn(Optional.of(connection));
        when(accessTokenService.getValidCredential(memberId))
                .thenReturn(new AccessCredential("access-token", "sender@gmail.com"));
        when(historyClient.getMessageChanges("access-token", "100"))
                .thenThrow(new GmailHistoryExpiredException("expired"));
        when(messageRepository
                .findAllByMemberIdAndThreadRootIsNullAndDeletedFalseOrderByCreatedAtDesc(memberId))
                .thenReturn(List.of(root));

        service.process(request("sender@gmail.com", "400"));

        verify(replyService).getConversation(memberId, root.getMessageId());
        assertEquals("400", connection.getGmailHistoryId());
    }

    private GmailOAuthConnection connection(UUID memberId, String historyId) {
        GmailOAuthConnection connection = GmailOAuthConnection.builder()
                .member(Member.builder().id(memberId).build())
                .googleEmail("sender@gmail.com")
                .build();
        connection.updateHistoryId(historyId);
        return connection;
    }

    private GmailMessage rootMessage(UUID memberId, String threadId) {
        return GmailMessage.builder()
                .messageId(UUID.randomUUID())
                .memberId(memberId)
                .googleMessageId("original-id")
                .threadId(threadId)
                .senderEmail("sender@gmail.com")
                .toRecipients("customer@example.com")
                .ccRecipients("")
                .bccRecipients("")
                .subject("subject")
                .body("body")
                .build();
    }

    private GmailPubSubPushRequest request(String email, String historyId) {
        String json = "{\"emailAddress\":\"" + email
                + "\",\"historyId\":\"" + historyId + "\"}";
        String data = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(json.getBytes(StandardCharsets.UTF_8));
        return new GmailPubSubPushRequest(new Message(data, "pubsub-id", null), "subscription");
    }
}
