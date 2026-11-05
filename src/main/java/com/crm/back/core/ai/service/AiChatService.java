package com.crm.back.core.ai.service;

import com.crm.back.core.ai.client.OpenAiRequest;
import com.crm.back.core.ai.controller.dto.AiChatRequest;
import com.crm.back.core.ai.controller.dto.AiChatResponse;
import com.crm.back.core.ai.manager.AiManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AiChatService {

    private static final String USER_ROLE = "user";

    private final AiManager aiManager;

    public AiChatResponse chat(AiChatRequest request) {
        List<OpenAiRequest.Input> input = List.of(OpenAiRequest.Message.builder()
                .role(USER_ROLE)
                .content(request.message())
                .build());

        OpenAiRequest.Result result = aiManager.generateResponse(input);
        return new AiChatResponse(result.responseId(), result.message());
    }
}
