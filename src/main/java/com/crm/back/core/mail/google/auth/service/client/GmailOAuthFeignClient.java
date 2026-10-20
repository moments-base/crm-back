package com.crm.back.core.mail.google.auth.service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.crm.back.core.mail.google.auth.service.client.GmailOAuthClient.TokenPayload;

@FeignClient(name = "gmailOAuthFeignClient", url = "https://oauth2.googleapis.com")
public interface GmailOAuthFeignClient {

    @PostMapping(value = "/token", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    TokenPayload requestToken(@RequestBody MultiValueMap<String, String> form);

    @PostMapping(value = "/revoke", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    void revokeToken(@RequestBody MultiValueMap<String, String> form);
}
