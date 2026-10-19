package com.crm.back.core.mail.google.push.service.client;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.crm.back.core.mail.google.push.service.client.GmailWatchClient.WatchResponse;

@FeignClient(name = "gmailWatchFeignClient", url = "https://gmail.googleapis.com")
public interface GmailWatchFeignClient {

    @PostMapping("/gmail/v1/users/me/watch")
    WatchResponse watch(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @RequestBody Map<String, Object> request
    );

    @PostMapping("/gmail/v1/users/me/stop")
    void stop(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization);
}
