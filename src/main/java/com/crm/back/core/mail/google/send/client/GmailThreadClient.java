package com.crm.back.core.mail.google.send.client;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriUtils;

import com.crm.back.config.exception.OAuthException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class GmailThreadClient {

    private static final String GMAIL_API = "https://gmail.googleapis.com/gmail/v1/users/me";

    private final RestClient restClient;

    public ThreadPayload getThread(String accessToken, String threadId) {
        String encodedThreadId = UriUtils.encodePathSegment(threadId, StandardCharsets.UTF_8);
        try {
            ThreadPayload response = restClient.get()
                    .uri(GMAIL_API + "/threads/" + encodedThreadId + "?format=full")
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve()
                    .body(ThreadPayload.class);
            if (response == null || response.id() == null) {
                throw new IllegalStateException("Gmail 스레드 응답이 비어 있습니다.");
            }
            return response;
        } catch (RestClientResponseException e) {
            log.warn(
                    "Gmail thread lookup failed: HTTP {}, body={}",
                    e.getStatusCode().value(),
                    e.getResponseBodyAsString()
            );
            if (e.getStatusCode().value() == HttpStatus.FORBIDDEN.value()) {
                throw new OAuthException("Gmail 읽기 권한이 없습니다. Gmail 계정을 다시 연결해주세요.");
            }
            throw new OAuthException(
                    "Gmail 답장 조회에 실패했습니다. (HTTP " + e.getStatusCode().value() + ")"
            );
        }
    }

    public record ThreadPayload(
            String id,
            String historyId,
            List<MessagePayload> messages
    ) {
    }

    public record MessagePayload(
            String id,
            String threadId,
            List<String> labelIds,
            String snippet,
            String historyId,
            String internalDate,
            MessagePart payload
    ) {
    }

    public record MessagePart(
            String partId,
            String mimeType,
            String filename,
            List<Header> headers,
            MessagePartBody body,
            List<MessagePart> parts
    ) {
    }

    public record MessagePartBody(
            Integer size,
            String data,
            String attachmentId
    ) {
    }

    public record Header(String name, String value) {
    }
}
