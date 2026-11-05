package com.crm.back.core.ai.manager;

import com.crm.back.config.annotation.Facade;
import com.crm.back.core.ai.client.OpenAiClient;
import com.crm.back.core.ai.client.OpenAiRequest;
import com.crm.back.core.ai.client.OpenAiResponse;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Facade
@RequiredArgsConstructor
public class AiManager {

    private final OpenAiClient openAiClient;
    private final ToolManager toolManager;

    public OpenAiRequest.Result generateResponse(List<OpenAiRequest.Input> input) {
        List<OpenAiRequest.Tool> tools = toolManager.getTools();

        OpenAiResponse response = openAiClient.createResponse(input, tools, null);
        int toolCallRounds = 0;

        while (toolManager.hasToolCall(response)) {
            toolManager.validateToolCallRound(++toolCallRounds);
            List<OpenAiRequest.Input> toolOutputs = toolManager.executeTools(response);

            response = openAiClient.createResponse(toolOutputs, tools, response.id());
        }

        return OpenAiRequest.Result.from(response);
    }
}
