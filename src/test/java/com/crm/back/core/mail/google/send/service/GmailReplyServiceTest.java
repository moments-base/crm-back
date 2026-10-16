package com.crm.back.core.mail.google.send.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService.AccessCredential;
import com.crm.back.core.mail.google.send.client.GmailSendClient;
import com.crm.back.core.mail.google.send.client.GmailSendClient.SentMessage;
import com.crm.back.core.mail.google.send.client.GmailThreadClient;
import com.crm.back.core.mail.google.send.client.GmailThreadClient.Header;
import com.crm.back.core.mail.google.send.client.GmailThreadClient.MessagePart;
import com.crm.back.core.mail.google.send.client.GmailThreadClient.MessagePartBody;
import com.crm.back.core.mail.google.send.client.GmailThreadClient.MessagePayload;
import com.crm.back.core.mail.google.send.client.GmailThreadClient.ThreadPayload;
import com.crm.back.core.mail.google.send.dto.GmailConversationResponse;
import com.crm.back.core.mail.google.send.dto.GmailConversationResponse.Direction;
import com.crm.back.core.mail.google.send.dto.GmailReplySendRequest;
import com.crm.back.core.mail.google.send.dto.GmailReplySendResponse;
import com.crm.back.core.mail.google.send.mime.GmailMimeMessageFactory;
import com.crm.back.data.entity.mail.GmailMessage;
import com.crm.back.data.entity.mail.GmailMessageDirection;
import com.crm.back.data.repository.mail.GmailMessageRepository;

@ExtendWith(MockitoExtension.class)
class GmailReplyServiceTest {

    @Mock
    private GmailMessageRepository messageRepository;
    @Mock
    private GmailAccessTokenService accessTokenService;
    @Mock
    private GmailThreadClient threadClient;
    @Mock
    private GmailSendClient sendClient;
    @Mock
    private GmailMimeMessageFactory mimeMessageFactory;

    @InjectMocks
    private GmailReplyService service;

    @Test
    void returnsCompleteConversationIncludingOutgoingFollowUps() {
        UUID memberId = UUID.randomUUID();
        UUID messageId = UUID.randomUUID();
        GmailMessage sentMessage = sentMessage(messageId, memberId, "original-id", "thread-id");
        when(messageRepository.findByMessageIdAndMemberIdAndDeletedFalse(messageId, memberId))
                .thenReturn(Optional.of(sentMessage));
        when(accessTokenService.getValidCredential(memberId))
                .thenReturn(new AccessCredential("access-token", "sender@gmail.com"));
        GmailMessage storedReply = storedMessage(
                memberId,
                "reply-id",
                sentMessage,
                GmailMessageDirection.INCOMING,
                "customer@example.com",
                "reply",
                1
        );
        GmailMessage storedFollowUp = storedMessage(
                memberId,
                "follow-up-id",
                sentMessage,
                GmailMessageDirection.OUTGOING,
                "sender@gmail.com",
                "follow-up",
                2
        );
        when(messageRepository
                .findAllByMemberIdAndThreadIdAndDeletedFalse(
                        memberId,
                        "thread-id"
                ))
                .thenReturn(List.of(sentMessage, storedReply, storedFollowUp));
        when(threadClient.getThread("access-token", "thread-id"))
                .thenReturn(new ThreadPayload(
                        "thread-id",
                        "history-id",
                        List.of(
                                message("original-id", List.of("SENT"), "sender@gmail.com", "Subject", 1_000,
                                        textPart("text/plain", "original")),
                                message("reply-id", List.of("INBOX"), "customer@example.com", "Re: Subject", 2_000,
                                        textPart("text/plain", "reply")),
                                message("follow-up-id", List.of("SENT"), "sender@gmail.com", "Re: Subject", 3_000,
                                        textPart("text/plain", "follow-up"))
                        )
                ));

        GmailConversationResponse response = service.getConversation(memberId, messageId);

        assertEquals(3, response.messages().size());
        assertEquals(Direction.OUTGOING, response.messages().get(0).direction());
        assertEquals(Direction.INCOMING, response.messages().get(1).direction());
        assertEquals(Direction.OUTGOING, response.messages().get(2).direction());
        assertEquals("follow-up", response.messages().get(2).body());
        assertEquals(messageId, response.messages().get(2).threadRootMessageId());
        assertEquals(2, response.messages().get(2).replyOrder());
    }

    @Test
    void sendsReplyToLatestIncomingMessageInSameThread() {
        UUID memberId = UUID.randomUUID();
        UUID messageId = UUID.randomUUID();
        GmailMessage sentMessage = sentMessage(messageId, memberId, "original-id", "thread-id");
        when(messageRepository.findByMessageIdAndMemberIdAndDeletedFalse(messageId, memberId))
                .thenReturn(Optional.of(sentMessage));
        when(accessTokenService.getValidCredential(memberId))
                .thenReturn(new AccessCredential("access-token", "sender@gmail.com"));

        MessagePart replyPayload = new MessagePart(
                "0",
                "text/plain",
                "",
                List.of(
                        new Header("From", "Customer <customer@example.com>"),
                        new Header("Reply-To", "Support <support@example.com>"),
                        new Header("To", "sender@gmail.com"),
                        new Header("Cc", "manager@example.com"),
                        new Header("Subject", "Re: Subject"),
                        new Header("Message-ID", "<reply@example.com>"),
                        new Header("References", "<original@example.com>")
                ),
                textPart("text/plain", "reply").body(),
                List.of()
        );
        MessagePayload reply = new MessagePayload(
                "reply-id", "thread-id", List.of("INBOX"), "snippet", "history-id", "2000", replyPayload
        );
        GmailMessage persistedReply = GmailMessage.builder()
                .messageId(UUID.randomUUID())
                .memberId(memberId)
                .googleMessageId("reply-id")
                .threadId("thread-id")
                .threadRoot(sentMessage)
                .replyOrder(1)
                .direction(GmailMessageDirection.INCOMING)
                .senderEmail("customer@example.com")
                .toRecipients("sender@gmail.com")
                .ccRecipients("manager@example.com")
                .bccRecipients("")
                .subject("Re: Subject")
                .body("reply")
                .html(false)
                .build();
        when(messageRepository.findByMemberIdAndGoogleMessageIdAndDeletedFalse(memberId, "reply-id"))
                .thenReturn(Optional.of(persistedReply));
        when(messageRepository.findAllByMemberIdAndThreadIdAndDeletedFalse(memberId, "thread-id"))
                .thenReturn(List.of(sentMessage, persistedReply));
        when(threadClient.getThread("access-token", "thread-id"))
                .thenReturn(new ThreadPayload("thread-id", "history-id", List.of(reply)));
        when(mimeMessageFactory.createReply(
                "sender@gmail.com",
                List.of("support@example.com"),
                List.of("manager@example.com"),
                "Re: Subject",
                "answer",
                false,
                "<reply@example.com>",
                "<original@example.com> <reply@example.com>"
        )).thenReturn("raw-reply");
        when(sendClient.sendMessage("access-token", "raw-reply", "thread-id"))
                .thenReturn(new SentMessage("sent-reply-id", "thread-id", List.of("SENT")));

        GmailReplySendResponse response = service.sendReply(
                memberId,
                messageId,
                new GmailReplySendRequest("answer", false, true)
        );

        assertEquals(messageId, response.messageId());
        assertEquals("sent-reply-id", response.googleMessageId());
        verify(sendClient).sendMessage("access-token", "raw-reply", "thread-id");

        ArgumentCaptor<GmailMessage> captor = ArgumentCaptor.forClass(GmailMessage.class);
        verify(messageRepository, atLeastOnce()).save(captor.capture());
        GmailMessage outgoing = captor.getAllValues().stream()
                .filter(value -> "sent-reply-id".equals(value.getGoogleMessageId()))
                .findFirst()
                .orElseThrow();
        assertEquals(GmailMessageDirection.OUTGOING, outgoing.getDirection());
        assertEquals("answer", outgoing.getBody());
        assertEquals("support@example.com", outgoing.getToRecipients());
        assertEquals("manager@example.com", outgoing.getCcRecipients());
        assertEquals("<reply@example.com>", outgoing.getInReplyToHeader());
        assertSame(sentMessage, outgoing.getThreadRoot());
        assertEquals(2, outgoing.getReplyOrder());
    }

    private GmailMessage sentMessage(
            UUID messageId,
            UUID memberId,
            String googleMessageId,
            String threadId
    ) {
        return GmailMessage.builder()
                .messageId(messageId)
                .memberId(memberId)
                .googleMessageId(googleMessageId)
                .threadId(threadId)
                .senderEmail("sender@gmail.com")
                .toRecipients("customer@example.com")
                .ccRecipients("")
                .bccRecipients("")
                .subject("Subject")
                .body("original")
                .html(false)
                .build();
    }

    private GmailMessage storedMessage(
            UUID memberId,
            String googleMessageId,
            GmailMessage threadRoot,
            GmailMessageDirection direction,
            String senderEmail,
            String body,
            int replyOrder
    ) {
        return GmailMessage.builder()
                .messageId(UUID.randomUUID())
                .memberId(memberId)
                .googleMessageId(googleMessageId)
                .threadId("thread-id")
                .threadRoot(threadRoot)
                .replyOrder(replyOrder)
                .direction(direction)
                .senderEmail(senderEmail)
                .toRecipients("customer@example.com")
                .ccRecipients("")
                .bccRecipients("")
                .subject("Re: Subject")
                .body(body)
                .html(false)
                .build();
    }

    private MessagePayload message(
            String id,
            List<String> labels,
            String from,
            String subject,
            long internalDate,
            MessagePart content
    ) {
        List<Header> headers = List.of(
                new Header("From", from),
                new Header("Subject", subject)
        );
        MessagePart payload = new MessagePart(
                content.partId(),
                content.mimeType(),
                content.filename(),
                headers,
                content.body(),
                content.parts()
        );
        return new MessagePayload(
                id,
                "thread-id",
                labels,
                "snippet",
                "history-id",
                Long.toString(internalDate),
                payload
        );
    }

    private MessagePart multipart(MessagePart... parts) {
        return new MessagePart("", "multipart/alternative", "", List.of(), null, List.of(parts));
    }

    private MessagePart textPart(String mimeType, String body) {
        String data = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(body.getBytes(StandardCharsets.UTF_8));
        return new MessagePart(
                "0",
                mimeType,
                "",
                List.of(new Header("Content-Type", mimeType + "; charset=UTF-8")),
                new MessagePartBody(body.length(), data, null),
                List.of()
        );
    }

    private String normalized(String from) {
        int start = from.indexOf('<');
        int end = from.indexOf('>');
        return start >= 0 && end > start ? from.substring(start + 1, end) : from;
    }
}
