package com.crm.back.core.mail.google.send.service;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService.AccessCredential;
import com.crm.back.core.mail.google.send.client.GmailThreadClient;
import com.crm.back.core.mail.google.send.client.GmailThreadClient.Header;
import com.crm.back.core.mail.google.send.client.GmailThreadClient.MessagePart;
import com.crm.back.core.mail.google.send.client.GmailThreadClient.MessagePayload;
import com.crm.back.core.mail.google.send.client.GmailThreadClient.ThreadPayload;
import com.crm.back.core.mail.google.send.dto.GmailMessageReplyResponse;
import com.crm.back.core.mail.google.send.dto.GmailMessageReplyResponse.Reply;
import com.crm.back.data.entity.mail.GmailMessage;
import com.crm.back.data.repository.mail.GmailMessageRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GmailReplyService {

    private static final Pattern EMAIL_IN_ANGLE_BRACKETS = Pattern.compile("<([^>]+)>");
    private static final Pattern CHARSET = Pattern.compile(
            "charset\\s*=\\s*[\\\"']?([^;\\\"'\\s]+)",
            Pattern.CASE_INSENSITIVE
    );

    private final GmailMessageRepository messageRepository;
    private final GmailAccessTokenService accessTokenService;
    private final GmailThreadClient threadClient;

    public GmailMessageReplyResponse getReplies(UUID memberId, UUID messageId) {
        GmailMessage sentMessage = messageRepository
                .findByMessageIdAndMemberIdAndDeletedFalse(messageId, memberId)
                .orElseThrow(() -> new EntityNotFoundException("보낸 Gmail 메시지를 찾을 수 없습니다."));

        if (sentMessage.getThreadId() == null || sentMessage.getThreadId().isBlank()) {
            return response(sentMessage, List.of());
        }

        AccessCredential credential = accessTokenService.getValidCredential(memberId);
        ThreadPayload thread = threadClient.getThread(credential.accessToken(), sentMessage.getThreadId());
        List<Reply> replies = extractReplies(thread, sentMessage, credential.email());
        return response(sentMessage, replies);
    }

    private GmailMessageReplyResponse response(GmailMessage sentMessage, List<Reply> replies) {
        return GmailMessageReplyResponse.builder()
                .messageId(sentMessage.getMessageId())
                .threadId(sentMessage.getThreadId())
                .replied(!replies.isEmpty())
                .replyCount(replies.size())
                .replies(List.copyOf(replies))
                .build();
    }

    private List<Reply> extractReplies(
            ThreadPayload thread,
            GmailMessage sentMessage,
            String connectedEmail
    ) {
        List<MessagePayload> messages = thread.messages() == null ? List.of() : thread.messages();
        int originalIndex = originalMessageIndex(messages, sentMessage.getGoogleMessageId());
        List<Reply> replies = new ArrayList<>();

        for (int index = 0; index < messages.size(); index++) {
            MessagePayload message = messages.get(index);
            if (!isAfterOriginal(message, index, originalIndex, sentMessage.getCreatedAt())) {
                continue;
            }

            String from = header(message.payload(), "From");
            if (isOutgoing(message, from, connectedEmail, sentMessage.getSenderEmail())) {
                continue;
            }

            DecodedBody decodedBody = decodeBody(message.payload());
            replies.add(Reply.builder()
                    .googleMessageId(message.id())
                    .from(from)
                    .subject(header(message.payload(), "Subject"))
                    .receivedAt(receivedAt(message.internalDate()))
                    .body(decodedBody.value())
                    .html(decodedBody.html())
                    .build());
        }

        return replies.stream()
                .sorted(Comparator.comparing(
                        Reply::receivedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ))
                .toList();
    }

    private int originalMessageIndex(List<MessagePayload> messages, String googleMessageId) {
        for (int index = 0; index < messages.size(); index++) {
            if (googleMessageId.equals(messages.get(index).id())) {
                return index;
            }
        }
        return -1;
    }

    private boolean isAfterOriginal(
            MessagePayload message,
            int index,
            int originalIndex,
            LocalDateTime sentAt
    ) {
        if (originalIndex >= 0) {
            return index > originalIndex;
        }
        LocalDateTime receivedAt = receivedAt(message.internalDate());
        return sentAt == null || receivedAt == null || receivedAt.isAfter(sentAt);
    }

    private boolean isOutgoing(
            MessagePayload message,
            String from,
            String connectedEmail,
            String senderEmail
    ) {
        if (message.labelIds() != null && message.labelIds().contains("SENT")) {
            return true;
        }
        String fromEmail = normalizeEmail(from);
        return fromEmail.equals(normalizeEmail(connectedEmail))
                || fromEmail.equals(normalizeEmail(senderEmail));
    }

    private String normalizeEmail(String value) {
        if (value == null) {
            return "";
        }
        Matcher matcher = EMAIL_IN_ANGLE_BRACKETS.matcher(value);
        String email = matcher.find() ? matcher.group(1) : value;
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String header(MessagePart payload, String name) {
        if (payload == null || payload.headers() == null) {
            return "";
        }
        return payload.headers().stream()
                .filter(header -> name.equalsIgnoreCase(header.name()))
                .map(Header::value)
                .findFirst()
                .orElse("");
    }

    private DecodedBody decodeBody(MessagePart payload) {
        MessagePart plainText = findBodyPart(payload, "text/plain");
        if (plainText != null) {
            return new DecodedBody(decodeData(plainText), false);
        }
        MessagePart html = findBodyPart(payload, "text/html");
        if (html != null) {
            return new DecodedBody(decodeData(html), true);
        }
        return new DecodedBody("", false);
    }

    private MessagePart findBodyPart(MessagePart part, String mimeType) {
        if (part == null) {
            return null;
        }
        if (mimeType.equalsIgnoreCase(part.mimeType())
                && (part.filename() == null || part.filename().isBlank())
                && part.body() != null
                && part.body().data() != null
                && !part.body().data().isBlank()) {
            return part;
        }
        if (part.parts() == null) {
            return null;
        }
        for (MessagePart child : part.parts()) {
            MessagePart found = findBodyPart(child, mimeType);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private String decodeData(MessagePart part) {
        byte[] decoded = Base64.getUrlDecoder().decode(part.body().data());
        return new String(decoded, charset(part));
    }

    private Charset charset(MessagePart part) {
        String contentType = header(part, "Content-Type");
        Matcher matcher = CHARSET.matcher(contentType);
        if (!matcher.find()) {
            return StandardCharsets.UTF_8;
        }
        try {
            return Charset.forName(matcher.group(1));
        } catch (IllegalArgumentException ignored) {
            return StandardCharsets.UTF_8;
        }
    }

    private LocalDateTime receivedAt(String internalDate) {
        if (internalDate == null || internalDate.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(Long.parseLong(internalDate)),
                    ZoneId.systemDefault()
            );
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private record DecodedBody(String value, boolean html) {
    }
}
