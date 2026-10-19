package com.crm.back.core.mail.google.push.service.client;

import com.crm.back.config.annotation.Client;
import com.crm.back.config.exception.OAuthException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

@Slf4j
@Client
@RequiredArgsConstructor
public class GmailWatchClient {

    private final GmailWatchFeignClient watchFeignClient;

    public WatchResponse watchInbox(String accessToken, String topicName) {
        try {
            WatchResponse response = watchFeignClient.watch(
                    bearer(accessToken),
                    Map.of(
                            "topicName", topicName,
                            "labelIds", List.of("INBOX"),
                            "labelFilterBehavior", "INCLUDE"
                    )
            );
            if (response == null || response.historyId() == null || response.expiration() == null) {
                throw new IllegalStateException("Gmail watch 응답이 올바르지 않습니다.");
            }
            return response;
        } catch (FeignException e) {
            log.warn(
                    "Gmail watch registration failed: HTTP {}, body={}",
                    e.status(),
                    e.contentUTF8()
            );
            throw new OAuthException(
                    "Gmail Push 알림 등록에 실패했습니다. (HTTP " + e.status() + ")"
            );
        }
    }

    public void stop(String accessToken) {
        try {
            watchFeignClient.stop(bearer(accessToken));
        } catch (FeignException e) {
            log.warn(
                    "Gmail watch stop failed: HTTP {}, body={}",
                    e.status(),
                    e.contentUTF8()
            );
            throw new OAuthException(
                    "Gmail Push 알림 해제에 실패했습니다. (HTTP " + e.status() + ")"
            );
        }
    }

    private String bearer(String accessToken) {
        return "Bearer " + accessToken;
    }

    public record WatchResponse(String historyId, String expiration) {
    }
}
