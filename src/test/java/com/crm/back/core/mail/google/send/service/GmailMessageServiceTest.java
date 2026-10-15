package com.crm.back.core.mail.google.send.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService.AccessCredential;
import com.crm.back.core.mail.google.send.client.GmailSendClient;
import com.crm.back.core.mail.google.send.client.GmailSendClient.SentMessage;
import com.crm.back.core.mail.google.send.config.GmailReadReceiptProperties;
import com.crm.back.core.mail.google.send.dto.GmailSendRequest;
import com.crm.back.core.mail.google.send.dto.GmailSendResponse;
import com.crm.back.core.mail.google.send.mime.GmailMimeMessageFactory;

@ExtendWith(MockitoExtension.class)
class GmailMessageServiceTest {

    @Mock
    private GmailAccessTokenService accessTokenService;
    @Mock
    private GmailSendClient googleClient;
    @Mock
    private GmailReadReceiptProperties readReceiptProperties;
    @Mock
    private GmailMessageRecordService messageRecordService;
    @Mock
    private GmailMimeMessageFactory mimeMessageFactory;

    @InjectMocks
    private GmailMessageService service;

    @Test
    void sendsAndStoresMessage() {
        UUID memberId = UUID.randomUUID();
        GmailSendRequest request = new GmailSendRequest(
                List.of("receiver@example.com"),
                null,
                null,
                "제목",
                "본문",
                false
        );
        String readReceiptUrl = "https://api.momentbase.com/read/message-id";

        when(accessTokenService.getValidCredential(memberId))
                .thenReturn(new AccessCredential("access-token", "sender@gmail.com"));
        when(readReceiptProperties.readReceiptUrl(any(UUID.class))).thenReturn(readReceiptUrl);
        when(mimeMessageFactory.create("sender@gmail.com", request, readReceiptUrl))
                .thenReturn("raw-message");
        when(googleClient.sendMessage("access-token", "raw-message"))
                .thenReturn(new SentMessage("message-id", "thread-id", List.of("SENT")));

        GmailSendResponse response = service.send(memberId, request);

        assertEquals("message-id", response.googleMessageId());
        assertEquals("thread-id", response.threadId());
        verify(messageRecordService).recordSent(
                response.messageId(),
                memberId,
                "sender@gmail.com",
                request,
                "message-id",
                "thread-id"
        );
    }
}
