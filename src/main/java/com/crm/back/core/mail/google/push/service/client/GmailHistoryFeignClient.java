package com.crm.back.core.mail.google.push.service.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "gmailHistoryFeignClient", url = "https://gmail.googleapis.com")
public interface GmailHistoryFeignClient {

    @GetMapping("/gmail/v1/users/me/history")
    HistoryResponse getHistory(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @RequestParam("startHistoryId") String startHistoryId,
            @RequestParam("historyTypes") String historyType,
            @RequestParam(value = "pageToken", required = false) String pageToken
    );

    record HistoryResponse(
            List<History> history,
            String nextPageToken,
            String historyId
    ) {
    }

    record History(String id, List<MessageAdded> messagesAdded) {
    }

    record MessageAdded(MessageReference message) {
    }

    record MessageReference(String id, String threadId) {
    }
}
