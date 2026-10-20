package com.crm.back.core.auth.service.client;

import com.crm.back.core.auth.controller.dto.GoogleTokenResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "googleAuthFeignClient", url = "https://oauth2.googleapis.com")
public interface GoogleAuthFeignClient {

    @PostMapping(value = "/token", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    GoogleTokenResponse getToken(@RequestBody MultiValueMap<String, String> formParams);
}

