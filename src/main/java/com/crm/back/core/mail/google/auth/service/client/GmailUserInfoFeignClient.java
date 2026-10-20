package com.crm.back.core.mail.google.auth.service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import com.crm.back.core.mail.google.auth.service.client.GmailOAuthClient.Profile;

@FeignClient(name = "gmailUserInfoFeignClient", url = "https://openidconnect.googleapis.com")
public interface GmailUserInfoFeignClient {

    @GetMapping("/v1/userinfo")
    Profile getProfile(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization);
}
