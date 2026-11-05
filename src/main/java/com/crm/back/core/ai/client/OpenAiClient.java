package com.crm.back.core.ai.client;

import com.crm.back.config.exception.AiIntegrationException;
import com.crm.back.core.ai.config.OpenAiProperties;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OpenAiClient {

    private final OpenAiProperties properties;
    private final OpenAiFeignClient openAiFeignClient;

    public OpenAiResponse createResponse(
            List<OpenAiRequest.Input> input,
            List<OpenAiRequest.Tool> tools,
            String previousResponseId
    ) {
        if (!StringUtils.hasText(properties.apiKey())) {
            throw new AiIntegrationException("OpenAI API 키가 설정되지 않았습니다.");
        }

        OpenAiRequest request = OpenAiRequest.builder()
                .model(properties.model())
                .instructions(properties.instructions())
                .input(input)
                .store(true)
                .tools(tools)
                .previousResponseId(previousResponseId)
                .build();

        try {
            OpenAiResponse response = openAiFeignClient.createResponse(
                    "Bearer " + properties.apiKey(),
                    request
            );

            return response;
        } catch (FeignException e) {
            log.warn("OpenAI API 호출 실패: HTTP {}", e.status());
            throw new AiIntegrationException("AI 응답을 생성하지 못했습니다.", e);
        }
    }
}
