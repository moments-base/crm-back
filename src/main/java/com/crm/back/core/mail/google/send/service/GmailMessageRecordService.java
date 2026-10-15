package com.crm.back.core.mail.google.send.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.core.mail.google.send.dto.GmailSendRequest;
import com.crm.back.core.mail.google.send.dto.GmailMessageReadStatusResponse;
import com.crm.back.data.entity.mail.GmailMessage;
import com.crm.back.data.repository.mail.GmailMessageRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GmailMessageRecordService {

    private final GmailMessageRepository messageRepository;

    @Transactional
    public void recordSent(
            UUID messageId,
            UUID memberId,
            String senderEmail,
            GmailSendRequest request,
            String googleMessageId,
            String threadId
    ) {
        messageRepository.save(GmailMessage.builder()
                .messageId(messageId)
                .memberId(memberId)
                .googleMessageId(googleMessageId)
                .threadId(threadId)
                .senderEmail(senderEmail)
                .toRecipients(serializeRecipients(request.to()))
                .ccRecipients(serializeRecipients(request.cc()))
                .bccRecipients(serializeRecipients(request.bcc()))
                .subject(request.subject())
                .body(request.body())
                .html(request.html())
                .build());
    }

    @Transactional
    public void markOpened(UUID messageId) {
        messageRepository.findById(messageId)
                .ifPresent(message -> message.markOpened(LocalDateTime.now()));
    }

    public GmailMessageReadStatusResponse getReadStatus(UUID messageId, UUID memberId) {
        GmailMessage message = messageRepository.findByMessageIdAndMemberId(messageId, memberId)
                .orElseThrow(() -> new EntityNotFoundException("Gmail 메시지를 찾을 수 없습니다."));
        List<LocalDateTime> openedAt = List.copyOf(message.getOpenedAt());

        return GmailMessageReadStatusResponse.builder()
                .messageId(message.getMessageId())
                .googleMessageId(message.getGoogleMessageId())
                .opened(!openedAt.isEmpty())
                .openedAt(openedAt)
                .openCount(openedAt.size())
                .build();
    }

    private String serializeRecipients(List<String> recipients) {
        if (recipients == null || recipients.isEmpty()) {
            return "";
        }
        return String.join("\n", recipients);
    }
}
