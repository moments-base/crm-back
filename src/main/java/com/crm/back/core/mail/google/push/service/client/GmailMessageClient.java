package com.crm.back.core.mail.google.push.service.client;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.crm.back.config.annotation.Client;
import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.mail.google.GmailQuotedMessageTrimmer;
import com.crm.back.core.mail.google.push.service.client.GmailMessageFeignClient.AttachmentResponse;
import com.crm.back.core.mail.google.push.service.client.GmailMessageFeignClient.Header;
import com.crm.back.core.mail.google.push.service.client.GmailMessageFeignClient.MessagePart;
import com.crm.back.core.mail.google.push.service.client.GmailMessageFeignClient.MessageResponse;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Client
@RequiredArgsConstructor
public class GmailMessageClient {

    private static final Pattern CHARSET = Pattern.compile(
            "charset\\s*=\\s*[\\\"']?([^;\\\"'\\s]+)",
            Pattern.CASE_INSENSITIVE
    );

    private final GmailMessageFeignClient messageFeignClient;

    public ReceivedMessage getMessage(String accessToken, String messageId) {
        try {
            MessageResponse response = messageFeignClient.getMessage(
                    bearer(accessToken),
                    messageId,
                    "full"
            );
            if (response == null || response.id() == null || response.id().isBlank()) {
                throw new IllegalStateException("Gmail Message API 응답이 비어 있습니다.");
            }

            DecodedBody body = decodeBody(accessToken, response.id(), response.payload());
            return new ReceivedMessage(
                    response.id(),
                    response.threadId(),
                    header(response.payload(), "From"),
                    header(response.payload(), "To"),
                    header(response.payload(), "Cc"),
                    header(response.payload(), "Bcc"),
                    header(response.payload(), "Subject"),
                    body.value(),
                    body.html(),
                    header(response.payload(), "Message-ID"),
                    header(response.payload(), "In-Reply-To"),
                    sentAt(response.internalDate())
            );
        } catch (FeignException e) {
            log.warn(
                    "Gmail Message API request failed: messageId={}, HTTP {}, body={}",
                    messageId,
                    e.status(),
                    e.contentUTF8()
            );
            throw new OAuthException(
                    "Gmail 메시지 조회에 실패했습니다. (HTTP " + e.status() + ")"
            );
        }
    }

    private DecodedBody decodeBody(
            String accessToken,
            String messageId,
            MessagePart payload
    ) {
        MessagePart plainText = findBodyPart(payload, "text/plain");
        if (plainText != null) {
            return new DecodedBody(decodeData(accessToken, messageId, plainText), false);
        }

        MessagePart html = findBodyPart(payload, "text/html");
        if (html != null) {
            return new DecodedBody(decodeData(accessToken, messageId, html), true);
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
                && hasBody(part)) {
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

    private boolean hasBody(MessagePart part) {
        return hasText(part.body().data()) || hasText(part.body().attachmentId());
    }

    private String decodeData(String accessToken, String messageId, MessagePart part) {
        String encoded = part.body().data();
        if (!hasText(encoded)) {
            AttachmentResponse attachment = messageFeignClient.getAttachment(
                    bearer(accessToken),
                    messageId,
                    part.body().attachmentId()
            );
            encoded = attachment == null ? null : attachment.data();
        }
        if (!hasText(encoded)) {
            return "";
        }
        String body = new String(Base64.getUrlDecoder().decode(encoded), charset(part));
        return GmailQuotedMessageTrimmer.trim(body);
    }

    private Charset charset(MessagePart part) {
        Matcher matcher = CHARSET.matcher(header(part, "Content-Type"));
        if (!matcher.find()) {
            return StandardCharsets.UTF_8;
        }
        try {
            return Charset.forName(matcher.group(1));
        } catch (IllegalArgumentException ignored) {
            return StandardCharsets.UTF_8;
        }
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

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String bearer(String accessToken) {
        return "Bearer " + accessToken;
    }

    private LocalDateTime sentAt(String internalDate) {
        if (!hasText(internalDate)) {
            return null;
        }
        try {
            return LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(Long.parseLong(internalDate)),
                    ZoneId.systemDefault()
            );
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public record ReceivedMessage(
            String messageId,
            String threadId,
            String from,
            String to,
            String cc,
            String bcc,
            String subject,
            String body,
            boolean html,
            String messageIdHeader,
            String inReplyToHeader,
            LocalDateTime sentAt
    ) {
    }

    private record DecodedBody(String value, boolean html) {
    }
}
