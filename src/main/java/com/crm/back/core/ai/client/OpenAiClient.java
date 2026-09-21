package com.crm.back.core.ai.client;

import java.util.List;

import com.crm.back.core.ai.dto.OpenAiChatRequest;
import com.crm.back.core.ai.dto.OpenAiChatResponse;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class OpenAiClient {

    @Value("${openai.api-key:}")
    private String apiKey;

    @Value("${openai.model:gpt-4o-mini}")
    private String defaultModel;

    private final OpenAiFeignClient openAiFeignClient;

    public OpenAiChatResponse sendPrompt(String prompt) {
        return sendPrompt(defaultModel, prompt);
    }

    public OpenAiChatResponse sendPrompt(String model, String prompt) {
        if (!StringUtils.hasText(apiKey)) {
            log.error("OpenAI API 키가 설정되지 않았습니다.");
            throw new IllegalArgumentException("OpenAI API 키가 설정되지 않았습니다. .env 파일의 OPENAI_API_KEY 설정을 확인해주세요.");
        }

        String targetModel = StringUtils.hasText(model) ? model : defaultModel;

        OpenAiChatRequest request = OpenAiChatRequest.builder()
                .model(targetModel)
                .messages(List.of(
                        OpenAiChatRequest.ChatMessage.builder()
                                .role("user")
                                .content(prompt)
                                .build()
                ))
                .build();

        try {
            OpenAiChatResponse response = openAiFeignClient.createChatCompletion("Bearer " + apiKey.trim(), request);

            if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
                log.error("OpenAI 응답이 비어있습니다.");
                throw new IllegalStateException("OpenAI로부터 유효한 응답을 받지 못했습니다.");
            }

            return response;
        } catch (FeignException e) {
            log.error("OpenAI API 호출 실패 (Feign): HTTP {} - {}", e.status(), e.contentUTF8());
            throw new IllegalArgumentException("OpenAI API 호출 중 오류가 발생했습니다: " + e.contentUTF8());
        } catch (Exception e) {
            log.error("OpenAI 통신 에러: ", e);
            throw new IllegalStateException("OpenAI 서버와 통신 중 오류가 발생했습니다: " + e.getMessage());
        }
    }

    public String getDefaultModel() {
        return defaultModel;
    }
}
