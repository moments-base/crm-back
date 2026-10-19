package com.crm.back.core.mail.google.send.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService.AccessCredential;
import com.crm.back.core.mail.google.send.service.client.GmailSendClient;
import com.crm.back.core.mail.google.send.service.client.GmailSendClient.SentMessage;
import com.crm.back.core.mail.google.send.config.GmailReadReceiptProperties;
import com.crm.back.core.mail.google.send.controller.dto.GmailSendRequest;
import com.crm.back.core.mail.google.send.controller.dto.GmailSendResponse;
import com.crm.back.core.mail.google.send.service.mime.GmailMimeMessageFactory;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class GmailMessageService {

    private final GmailAccessTokenService accessTokenService;
    private final GmailSendClient googleClient;
    private final GmailReadReceiptProperties readReceiptProperties;
    private final GmailMessageRecordService messageRecordService;
    private final GmailMimeMessageFactory mimeMessageFactory;

    public GmailSendResponse send(UUID memberId, GmailSendRequest request) {
        AccessCredential credential = accessTokenService.getValidCredential(memberId);
        UUID messageId = UUID.randomUUID();
        String readReceiptUrl = readReceiptProperties.readReceiptUrl(messageId);
        String rawMessage = mimeMessageFactory.create(credential.email(), request, readReceiptUrl);
        SentMessage sent = googleClient.sendMessage(credential.accessToken(), rawMessage);
        messageRecordService.recordSent(
                messageId,
                memberId,
                credential.email(),
                request,
                sent.id(),
                sent.threadId()
        );
        return GmailSendResponse.builder()
                .googleMessageId(sent.id())
                .threadId(sent.threadId())
                .labelIds(sent.labelIds())
                .messageId(messageId)
                .build();
    }
}
