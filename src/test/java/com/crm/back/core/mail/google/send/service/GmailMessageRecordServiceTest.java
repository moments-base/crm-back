package com.crm.back.core.mail.google.send.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.crm.back.core.mail.google.send.dto.GmailSendRequest;
import com.crm.back.data.entity.mail.GmailMessage;
import com.crm.back.data.repository.mail.GmailMessageRepository;

@ExtendWith(MockitoExtension.class)
class GmailMessageRecordServiceTest {

    @Mock
    private GmailMessageRepository messageRepository;

    @InjectMocks
    private GmailMessageRecordService service;

    @Test
    void storesSentMessageContent() {
        UUID messageId = UUID.randomUUID();
        UUID memberId = UUID.randomUUID();
        GmailSendRequest request = new GmailSendRequest(
                List.of("to@example.com"),
                List.of("cc@example.com"),
                List.of("bcc@example.com"),
                "제목",
                "메일 본문",
                true
        );

        service.recordSent(
                messageId,
                memberId,
                "sender@gmail.com",
                request,
                "message-id",
                "thread-id"
        );

        ArgumentCaptor<GmailMessage> captor = ArgumentCaptor.forClass(GmailMessage.class);
        verify(messageRepository).save(captor.capture());
        GmailMessage saved = captor.getValue();

        assertEquals(messageId, saved.getMessageId());
        assertEquals(memberId, saved.getMemberId());
        assertEquals("sender@gmail.com", saved.getSenderEmail());
        assertEquals("to@example.com", saved.getToRecipients());
        assertEquals("cc@example.com", saved.getCcRecipients());
        assertEquals("bcc@example.com", saved.getBccRecipients());
        assertEquals("제목", saved.getSubject());
        assertEquals("메일 본문", saved.getBody());
        assertTrue(saved.isHtml());
        assertTrue(saved.getOpenedAt().isEmpty());
    }

    @Test
    void recordsOpenTimeAndCount() {
        UUID messageId = UUID.randomUUID();
        GmailMessage message = GmailMessage.builder()
                .messageId(messageId)
                .memberId(UUID.randomUUID())
                .googleMessageId("google-message-id")
                .senderEmail("sender@gmail.com")
                .toRecipients("to@example.com")
                .ccRecipients("")
                .bccRecipients("")
                .subject("제목")
                .body("본문")
                .html(false)
                .build();
        when(messageRepository.findById(messageId)).thenReturn(Optional.of(message));

        service.markOpened(messageId);
        service.markOpened(messageId);

        assertEquals(2, message.getOpenedAt().size());
        assertNotNull(message.getOpenedAt().get(0));
        assertNotNull(message.getOpenedAt().get(1));
    }
}
