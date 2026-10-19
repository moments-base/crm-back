package com.crm.back.core.mail.google.send.service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.crm.back.core.mail.google.send.service.client.GmailThreadClient.ThreadPayload;

@FeignClient(name = "gmailThreadFeignClient", url = "https://gmail.googleapis.com")
public interface GmailThreadFeignClient {

    @GetMapping("/gmail/v1/users/me/threads/{threadId}")
    ThreadPayload getThread(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @PathVariable("threadId") String threadId,
            @RequestParam("format") String format
    );
}
