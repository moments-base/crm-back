package com.crm.back.core.mail.google.send.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.core.mail.google.send.controller.dto.GmailMessageListResponse;
import com.crm.back.core.mail.google.send.controller.dto.GmailSendRequest;
import com.crm.back.data.entity.mail.GmailMessage;
import com.crm.back.data.entity.mail.GmailMessageDirection;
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
                .direction(GmailMessageDirection.OUTGOING)
                .sentAt(LocalDateTime.now())
                .build());
    }

    @Transactional
    public void markOpened(UUID messageId) {
        messageRepository.findById(messageId)
                .ifPresent(message -> message.markOpened(LocalDateTime.now()));
    }

    public List<GmailMessageListResponse> getSentMessages(UUID memberId) {
        List<GmailMessage> messages = messageRepository
                .findAllByMemberIdAndThreadRootIsNullAndDeletedFalseOrderByCreatedAtDesc(memberId);
        Set<UUID> repliedMessageIds = Set.copyOf(
                messageRepository.findThreadRootIdsWithIncomingReply(memberId)
        );

        return messages
                .stream()
                .map(message -> GmailMessageListResponse.from(
                        message,
                        repliedMessageIds.contains(message.getMessageId())
                ))
                .toList();
    }

    private String serializeRecipients(List<String> recipients) {
        if (recipients == null || recipients.isEmpty()) {
            return "";
        }
        return String.join("\n", recipients);
    }
}
