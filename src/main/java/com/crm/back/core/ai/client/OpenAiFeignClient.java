package com.crm.back.core.ai.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "openAiFeignClient", url = "${openai.base-url}")
public interface OpenAiFeignClient {

    @PostMapping(
            value = "/responses",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    OpenAiResponse createResponse(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String bearerToken,
            @RequestBody OpenAiRequest request
    );
}
