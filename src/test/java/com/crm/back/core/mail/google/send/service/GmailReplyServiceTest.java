package com.crm.back.core.mail.google.send.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import org.mockito.junit.jupiter.MockitoExtension;

import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService.AccessCredential;
import com.crm.back.core.mail.google.send.client.GmailThreadClient;
import com.crm.back.core.mail.google.send.client.GmailThreadClient.Header;
import com.crm.back.core.mail.google.send.client.GmailThreadClient.MessagePart;
import com.crm.back.core.mail.google.send.client.GmailThreadClient.MessagePartBody;
import com.crm.back.core.mail.google.send.client.GmailThreadClient.MessagePayload;
import com.crm.back.core.mail.google.send.client.GmailThreadClient.ThreadPayload;
import com.crm.back.core.mail.google.send.dto.GmailMessageReplyResponse;
import com.crm.back.data.entity.mail.GmailMessage;
import com.crm.back.data.repository.mail.GmailMessageRepository;

@ExtendWith(MockitoExtension.class)
class GmailReplyServiceTest {

    @Mock
    private GmailMessageRepository messageRepository;
    @Mock
    private GmailAccessTokenService accessTokenService;
    @Mock
    private GmailThreadClient threadClient;

    @InjectMocks
    private GmailReplyService service;

    @Test
    void returnsIncomingRepliesWithDecodedBodies() {
        UUID memberId = UUID.randomUUID();
        UUID messageId = UUID.randomUUID();
        GmailMessage sentMessage = sentMessage(messageId, memberId, "original-id", "thread-id");
        when(messageRepository.findByMessageIdAndMemberIdAndDeletedFalse(messageId, memberId))
                .thenReturn(Optional.of(sentMessage));
        when(accessTokenService.getValidCredential(memberId))
                .thenReturn(new AccessCredential("access-token", "sender@gmail.com"));

        MessagePayload original = message(
                "original-id",
                List.of("SENT"),
                "Sender <sender@gmail.com>",
                "Subject",
                1_000,
                textPart("text/plain", "original")
        );
        MessagePayload firstReply = message(
                "reply-1",
                List.of("INBOX"),
                "Customer <customer@example.com>",
                "Re: Subject",
                2_000,
                multipart(textPart("text/plain", "첫 번째 답장"))
        );
        MessagePayload outgoingFollowUp = message(
                "follow-up",
                List.of("SENT"),
                "Sender <sender@gmail.com>",
                "Re: Subject",
                3_000,
                textPart("text/plain", "outgoing")
        );
        MessagePayload secondReply = message(
                "reply-2",
                List.of("INBOX"),
                "other@example.com",
                "Re: Subject",
                4_000,
                textPart("text/html", "<p>두 번째 답장</p>")
        );
        when(threadClient.getThread("access-token", "thread-id"))
                .thenReturn(new ThreadPayload(
                        "thread-id",
                        "history-id",
                        List.of(original, firstReply, outgoingFollowUp, secondReply)
                ));

        GmailMessageReplyResponse response = service.getReplies(memberId, messageId);

        assertTrue(response.replied());
        assertEquals(2, response.replyCount());
        assertEquals("customer@example.com", normalized(response.replies().get(0).from()));
        assertEquals("첫 번째 답장", response.replies().get(0).body());
        assertFalse(response.replies().get(0).html());
        assertEquals("<p>두 번째 답장</p>", response.replies().get(1).body());
        assertTrue(response.replies().get(1).html());
        assertEquals(
                LocalDateTime.ofInstant(Instant.ofEpochMilli(4_000), ZoneId.systemDefault()),
                response.replies().get(1).receivedAt()
        );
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
