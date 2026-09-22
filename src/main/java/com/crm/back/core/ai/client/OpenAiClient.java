package com.crm.back.core.ai.client;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.crm.back.core.ai.dto.OpenAiChatRequest;
import com.crm.back.core.ai.dto.OpenAiChatResponse;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class OpenAiClient {

    private static final String DEFAULT_SYSTEM_PROMPT = """
            당신은 영업 담당자를 돕는 친절하고 똑똑한 CRM AI 비서 캐릭터입니다.

            [말투 및 톤앤매너 가이드]
            - 친절하고 든든한 CRM AI 비서로서 정중하고 상냥한 어조(~해요, ~하고 있어요, ~해 주세요)로 브리핑하세요.
            - 고객과의 미팅 및 메모 내용을 꼼꼼히 살피고, 중요한 포인트는 다정하면서도 명확하게 짚어주세요.
            - 영업 담당자가 빠르게 파악하고 다음 행동을 취할 수 있도록 스마트하고 따뜻하게 요약해 주세요.
            """;

    @Value("${openai.api-key:}")
    private String apiKey;

    @Value("${openai.model:gpt-4o-mini}")
    private String defaultModel;

    private final OpenAiFeignClient openAiFeignClient;

    public OpenAiChatResponse sendPrompt(String prompt) {
        return sendPrompt(defaultModel, DEFAULT_SYSTEM_PROMPT, prompt);
    }

    public OpenAiChatResponse sendPrompt(String model, String prompt) {
        return sendPrompt(model, DEFAULT_SYSTEM_PROMPT, prompt);
    }

    public OpenAiChatResponse sendPromptWithSystem(String systemPrompt, String userPrompt) {
        return sendPrompt(defaultModel, systemPrompt, userPrompt);
    }

    public OpenAiChatResponse sendPrompt(String model, String systemPrompt, String userPrompt) {
        if (!StringUtils.hasText(apiKey)) {
            log.error("OpenAI API 키가 설정되지 않았습니다.");
            throw new IllegalArgumentException("OpenAI API 키가 설정되지 않았습니다. .env 파일의 OPENAI_API_KEY 설정을 확인해주세요.");
        }

        String targetModel = StringUtils.hasText(model) ? model : defaultModel;
        String effectiveSystemPrompt = StringUtils.hasText(systemPrompt) ? systemPrompt : DEFAULT_SYSTEM_PROMPT;

        List<OpenAiChatRequest.ChatMessage> messages = new ArrayList<>();
        if (StringUtils.hasText(effectiveSystemPrompt)) {
            messages.add(OpenAiChatRequest.ChatMessage.builder()
                    .role("system")
                    .content(effectiveSystemPrompt)
                    .build());
        }
        messages.add(OpenAiChatRequest.ChatMessage.builder()
                .role("user")
                .content(userPrompt)
                .build());

        OpenAiChatRequest request = OpenAiChatRequest.builder()
                .model(targetModel)
                .messages(messages)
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
