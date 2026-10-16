package com.crm.back.core.mail.google.send.client;

import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.crm.back.config.exception.OAuthException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class GmailSendClient {

    private static final String GMAIL_API = "https://gmail.googleapis.com/gmail/v1/users/me";

    private final RestClient restClient;

    public SentMessage sendMessage(String accessToken, String rawMessage) {
        return sendMessage(accessToken, rawMessage, null);
    }

    public SentMessage sendMessage(String accessToken, String rawMessage, String threadId) {
        try {
            Map<String, String> request = threadId == null || threadId.isBlank()
                    ? Map.of("raw", rawMessage)
                    : Map.of("raw", rawMessage, "threadId", threadId);
            SentMessage response = restClient.post()
                    .uri(GMAIL_API + "/messages/send")
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(SentMessage.class);
            if (response == null || response.id() == null) {
                throw new IllegalStateException("Gmail 발송 응답에 메시지 ID가 없습니다.");
            }
            return response;
        } catch (RestClientResponseException e) {
            log.warn(
                    "Gmail 메일 발송 failed: HTTP {}, body={}",
                    e.getStatusCode().value(),
                    e.getResponseBodyAsString()
            );
            throw new OAuthException(
                    "Gmail 메일 발송에 실패했습니다. (HTTP " + e.getStatusCode().value() + ")"
            );
        }
    }

    public record SentMessage(
            String id,
            String threadId,
            List<String> labelIds
    ) {
    }
}
