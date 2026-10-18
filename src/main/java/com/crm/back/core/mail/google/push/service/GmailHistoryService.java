package com.crm.back.core.mail.google.push.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.mail.google.push.client.GmailHistoryExpiredException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class GmailHistoryService {

    private static final String HISTORY_URL = "https://gmail.googleapis.com/gmail/v1/users/me/history";

    private final RestClient restClient;

    public HistoryChanges getMessageChanges(String accessToken, String startHistoryId) {
        List<MessageReference> messages = new ArrayList<>();
        String pageToken = null;
        String latestHistoryId = startHistoryId;

        do {
            HistoryResponse response = getPage(accessToken, startHistoryId, pageToken);
            if (response.history() != null) {
                response.history().stream()
                        .filter(history -> history.messagesAdded() != null)
                        .flatMap(history -> history.messagesAdded().stream())
                        .map(MessageAdded::message)
                        .filter(message -> message != null && message.id() != null)
                        .forEach(messages::add);
            }
            if (response.historyId() != null && !response.historyId().isBlank()) {
                latestHistoryId = response.historyId();
            }
            pageToken = response.nextPageToken();
        } while (pageToken != null && !pageToken.isBlank());

        return new HistoryChanges(List.copyOf(messages), latestHistoryId);
    }

    private HistoryResponse getPage(String accessToken, String startHistoryId, String pageToken) {
        try {
            UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(HISTORY_URL)
                    .queryParam("startHistoryId", startHistoryId)
                    .queryParam("historyTypes", "messageAdded");
            if (pageToken != null && !pageToken.isBlank()) {
                uriBuilder.queryParam("pageToken", pageToken);
            }

            HistoryResponse response = restClient.get()
                    .uri(uriBuilder.build().encode().toUri())
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve()
                    .body(HistoryResponse.class);
            if (response == null) {
                throw new IllegalStateException("Gmail History API 응답이 비어 있습니다.");
            }
            return response;
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
                throw new GmailHistoryExpiredException("Gmail historyId가 만료되었습니다.");
            }
            log.warn(
                    "Gmail History API request failed: HTTP {}, body={}",
                    e.getStatusCode().value(),
                    e.getResponseBodyAsString()
            );
            throw new OAuthException(
                    "Gmail 변경 이력 조회에 실패했습니다. (HTTP " + e.getStatusCode().value() + ")"
            );
        }
    }

    public record HistoryChanges(List<MessageReference> messages, String historyId) {
    }

    public record MessageReference(String id, String threadId) {
    }

    private record HistoryResponse(
            List<History> history,
            String nextPageToken,
            String historyId
    ) {
    }

    private record History(String id, List<MessageAdded> messagesAdded) {
    }

    private record MessageAdded(MessageReference message) {
    }
}
