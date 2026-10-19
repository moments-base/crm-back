package com.crm.back.core.mail.google.push.service;

import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.mail.google.push.service.client.GmailHistoryExpiredException;
import com.crm.back.core.mail.google.push.service.client.GmailHistoryFeignClient;
import com.crm.back.core.mail.google.push.service.client.GmailHistoryFeignClient.HistoryResponse;
import com.crm.back.core.mail.google.push.service.client.GmailHistoryFeignClient.MessageAdded;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GmailHistoryService {

    private final GmailHistoryFeignClient historyFeignClient;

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
                        .map(message -> new MessageReference(message.id(), message.threadId()))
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
            HistoryResponse response = historyFeignClient.getHistory(
                    bearer(accessToken),
                    startHistoryId,
                    "messageAdded",
                    pageToken
            );
            if (response == null) {
                throw new IllegalStateException("Gmail History API 응답이 비어 있습니다.");
            }
            return response;
        } catch (FeignException e) {
            if (e.status() == 404) {
                throw new GmailHistoryExpiredException("Gmail historyId가 만료되었습니다.");
            }
            log.warn(
                    "Gmail History API request failed: HTTP {}, body={}",
                    e.status(),
                    e.contentUTF8()
            );
            throw new OAuthException(
                    "Gmail 변경 이력 조회에 실패했습니다. (HTTP " + e.status() + ")"
            );
        }
    }

    private String bearer(String accessToken) {
        return "Bearer " + accessToken;
    }

    public record HistoryChanges(List<MessageReference> messages, String historyId) {
    }

    public record MessageReference(String id, String threadId) {
    }
}
