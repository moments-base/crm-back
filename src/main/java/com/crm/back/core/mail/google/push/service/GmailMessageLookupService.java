package com.crm.back.core.mail.google.push.service;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriUtils;

import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.mail.google.push.dto.GmailMessageDetail;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class GmailMessageLookupService {

    private static final String MESSAGE_URL =
            "https://gmail.googleapis.com/gmail/v1/users/me/messages/";
    private static final Pattern CHARSET = Pattern.compile(
            "charset\\s*=\\s*[\\\"']?([^;\\\"'\\s]+)",
            Pattern.CASE_INSENSITIVE
    );

    private final RestClient restClient;

    public GmailMessageDetail getMessage(String accessToken, String messageId) {
        MessageResponse message = requestMessage(accessToken, messageId);
        DecodedBody body = decodeBody(message.payload());
        return new GmailMessageDetail(
                message.id(),
                message.threadId(),
                header(message.payload(), "From"),
                header(message.payload(), "In-Reply-To"),
                header(message.payload(), "Subject"),
                body.value(),
                body.html()
        );
    }

    private MessageResponse requestMessage(String accessToken, String messageId) {
        String encodedMessageId = UriUtils.encodePathSegment(messageId, StandardCharsets.UTF_8);
        try {
            MessageResponse response = restClient.get()
                    .uri(MESSAGE_URL + encodedMessageId + "?format=full")
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve()
                    .body(MessageResponse.class);
            if (response == null || response.id() == null || response.id().isBlank()) {
                throw new IllegalStateException("Gmail Message API 응답이 비어 있습니다.");
            }
            return response;
        } catch (RestClientResponseException e) {
            log.warn(
                    "Gmail Message API request failed: messageId={}, HTTP {}, body={}",
                    messageId,
                    e.getStatusCode().value(),
                    e.getResponseBodyAsString()
            );
            throw new OAuthException(
                    "Gmail 메시지 조회에 실패했습니다. (HTTP " + e.getStatusCode().value() + ")"
            );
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

    private record MessageResponse(String id, String threadId, MessagePart payload) {
    }

    private record MessagePart(
            String partId,
            String mimeType,
            String filename,
            List<Header> headers,
            MessagePartBody body,
            List<MessagePart> parts
    ) {
    }

    private record MessagePartBody(Integer size, String data, String attachmentId) {
    }

    private record Header(String name, String value) {
    }

    private record DecodedBody(String value, boolean html) {
    }
}
