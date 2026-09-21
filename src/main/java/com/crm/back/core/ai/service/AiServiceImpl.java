package com.crm.back.core.ai.service;

import com.crm.back.core.ai.client.OpenAiClient;
import com.crm.back.core.ai.dto.AiHelloResponse;
import com.crm.back.core.ai.dto.OpenAiChatResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private static final String DEFAULT_HELLO_PROMPT = "hello";

    private final OpenAiClient openAiClient;

    @Override
    public AiHelloResponse sendHello() {
        return sendMessage(DEFAULT_HELLO_PROMPT);
    }

    @Override
    public AiHelloResponse sendMessage(String message) {
        String prompt = (message != null && !message.isBlank()) ? message : DEFAULT_HELLO_PROMPT;

        log.info("OpenAI API 호출 요청 - Prompt: {}", prompt);
        OpenAiChatResponse chatResponse = openAiClient.sendPrompt(prompt);

        String assistantReply = "";
        if (chatResponse.getChoices() != null && !chatResponse.getChoices().isEmpty()) {
            OpenAiChatResponse.Choice firstChoice = chatResponse.getChoices().get(0);
            if (firstChoice.getMessage() != null && firstChoice.getMessage().getContent() != null) {
                assistantReply = firstChoice.getMessage().getContent().trim();
            }
        }

        String modelUsed = chatResponse.getModel() != null ? chatResponse.getModel() : openAiClient.getDefaultModel();

        log.info("OpenAI API 응답 수신 완료 - Model: {}", modelUsed);

        return AiHelloResponse.builder()
                .prompt(prompt)
                .response(assistantReply)
                .model(modelUsed)
                .build();
    }
}
