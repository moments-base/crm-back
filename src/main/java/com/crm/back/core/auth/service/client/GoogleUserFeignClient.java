package com.crm.back.core.auth.service.client;

import com.crm.back.core.auth.controller.dto.GoogleUserInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "googleUserFeignClient", url = "https://www.googleapis.com")
public interface GoogleUserFeignClient {

    @GetMapping("/oauth2/v3/userinfo")
    GoogleUserInfo getUserInfo(@RequestHeader(HttpHeaders.AUTHORIZATION) String bearerToken);
}
