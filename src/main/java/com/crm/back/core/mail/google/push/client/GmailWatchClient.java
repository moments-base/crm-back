package com.crm.back.core.mail.google.push.client;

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
public class GmailWatchClient {

    private static final String WATCH_URL = "https://gmail.googleapis.com/gmail/v1/users/me/watch";
    private static final String STOP_URL = "https://gmail.googleapis.com/gmail/v1/users/me/stop";

    private final RestClient restClient;

    public WatchResponse watchInbox(String accessToken, String topicName) {
        try {
            WatchResponse response = restClient.post()
                    .uri(WATCH_URL)
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "topicName", topicName,
                            "labelIds", List.of("INBOX"),
                            "labelFilterBehavior", "INCLUDE"
                    ))
                    .retrieve()
                    .body(WatchResponse.class);
            if (response == null || response.historyId() == null || response.expiration() == null) {
                throw new IllegalStateException("Gmail watch 응답이 올바르지 않습니다.");
            }
            return response;
        } catch (RestClientResponseException e) {
            log.warn(
                    "Gmail watch registration failed: HTTP {}, body={}",
                    e.getStatusCode().value(),
                    e.getResponseBodyAsString()
            );
            throw new OAuthException(
                    "Gmail Push 알림 등록에 실패했습니다. (HTTP " + e.getStatusCode().value() + ")"
            );
        }
    }

    public void stop(String accessToken) {
        try {
            restClient.post()
                    .uri(STOP_URL)
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            log.warn(
                    "Gmail watch stop failed: HTTP {}, body={}",
                    e.getStatusCode().value(),
                    e.getResponseBodyAsString()
            );
            throw new OAuthException(
                    "Gmail Push 알림 해제에 실패했습니다. (HTTP " + e.getStatusCode().value() + ")"
            );
        }
    }

    public record WatchResponse(String historyId, String expiration) {
    }
}
