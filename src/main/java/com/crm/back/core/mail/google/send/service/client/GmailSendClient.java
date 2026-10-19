package com.crm.back.core.mail.google.send.service.client;

import java.util.List;
import java.util.Map;

import com.crm.back.config.annotation.Client;
import com.crm.back.config.exception.OAuthException;

import feign.FeignException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Client
@RequiredArgsConstructor
public class GmailSendClient {

    private final GmailSendFeignClient sendFeignClient;

    public SentMessage sendMessage(String accessToken, String rawMessage) {
        return sendMessage(accessToken, rawMessage, null);
    }

    public SentMessage sendMessage(String accessToken, String rawMessage, String threadId) {
        try {
            Map<String, String> request = threadId == null || threadId.isBlank()
                    ? Map.of("raw", rawMessage)
                    : Map.of("raw", rawMessage, "threadId", threadId);
            SentMessage response = sendFeignClient.sendMessage(bearer(accessToken), request);
            if (response == null || response.id() == null) {
                throw new IllegalStateException("Gmail 발송 응답에 메시지 ID가 없습니다.");
            }
            return response;
        } catch (FeignException e) {
            log.warn(
                    "Gmail 메일 발송 failed: HTTP {}, body={}",
                    e.status(),
                    e.contentUTF8()
            );
            throw new OAuthException(
                    "Gmail 메일 발송에 실패했습니다. (HTTP " + e.status() + ")"
            );
        }
    }

    private String bearer(String accessToken) {
        return "Bearer " + accessToken;
    }

    public record SentMessage(
            String id,
            String threadId,
            List<String> labelIds
    ) {
    }
}
