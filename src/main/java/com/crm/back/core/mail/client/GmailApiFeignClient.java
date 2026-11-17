package com.crm.back.core.mail.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "gmailApiFeignClient", url = "https://gmail.googleapis.com")
public interface GmailApiFeignClient {

    @PostMapping("/gmail/v1/users/me/messages/send")
    GmailMessageResponse send(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @RequestBody GmailMessageRequest request
    );
}
