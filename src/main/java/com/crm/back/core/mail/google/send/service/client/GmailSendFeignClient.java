package com.crm.back.core.mail.google.send.service.client;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.crm.back.core.mail.google.send.service.client.GmailSendClient.SentMessage;

@FeignClient(name = "gmailSendFeignClient", url = "https://gmail.googleapis.com")
public interface GmailSendFeignClient {

    @PostMapping("/gmail/v1/users/me/messages/send")
    SentMessage sendMessage(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @RequestBody Map<String, String> request
    );
}
