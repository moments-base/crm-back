package com.crm.back.core.mail.google.send.service.client;

import com.crm.back.config.annotation.Client;
import com.crm.back.config.exception.OAuthException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Client
@RequiredArgsConstructor
public class GmailThreadClient {

    private final GmailThreadFeignClient threadFeignClient;

    public ThreadPayload getThread(String accessToken, String threadId) {
        try {
            ThreadPayload response = threadFeignClient.getThread(
                    bearer(accessToken),
                    threadId,
                    "full"
            );
            if (response == null || response.id() == null) {
                throw new IllegalStateException("Gmail 스레드 응답이 비어 있습니다.");
            }
            return response;
        } catch (FeignException e) {
            log.warn(
                    "Gmail thread lookup failed: HTTP {}, body={}",
                    e.status(),
                    e.contentUTF8()
            );
            if (e.status() == 403) {
                throw new OAuthException("Gmail 읽기 권한이 없습니다. Gmail 계정을 다시 연결해주세요.");
            }
            throw new OAuthException(
                    "Gmail 답장 조회에 실패했습니다. (HTTP " + e.status() + ")"
            );
        }
    }

    private String bearer(String accessToken) {
        return "Bearer " + accessToken;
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
