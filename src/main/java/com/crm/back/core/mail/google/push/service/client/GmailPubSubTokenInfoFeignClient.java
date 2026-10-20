package com.crm.back.core.mail.google.push.service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.fasterxml.jackson.annotation.JsonProperty;

@FeignClient(name = "gmailPubSubTokenInfoFeignClient", url = "https://oauth2.googleapis.com")
public interface GmailPubSubTokenInfoFeignClient {

    @GetMapping("/tokeninfo")
    TokenInfo getTokenInfo(@RequestParam("id_token") String idToken);

    record TokenInfo(
            @JsonProperty("aud") String audience,
            String email,
            @JsonProperty("email_verified") String emailVerified,
            @JsonProperty("exp") Long expiration
    ) {
    }
}
