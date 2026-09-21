package com.crm.back.core.ai.client;

import com.crm.back.core.ai.dto.OpenAiChatRequest;
import com.crm.back.core.ai.dto.OpenAiChatResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "openAiFeignClient", url = "https://api.openai.com")
public interface OpenAiFeignClient {

    @PostMapping(value = "/v1/chat/completions", consumes = MediaType.APPLICATION_JSON_VALUE)
    OpenAiChatResponse createChatCompletion(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @RequestBody OpenAiChatRequest request
    );
}
