package com.crm.back.core.ai.manager;

import com.crm.back.config.annotation.Facade;
import com.crm.back.core.ai.client.OpenAiClient;
import com.crm.back.core.ai.client.OpenAiRequest;
import com.crm.back.core.ai.client.OpenAiResponse;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

@Facade
@RequiredArgsConstructor
public class AiManager {

    private final OpenAiClient openAiClient;
    private final ToolManager toolManager;

    public OpenAiRequest.Result generateResponse(List<OpenAiRequest.Input> input, UUID memberId) {
        List<OpenAiRequest.Tool> tools = toolManager.getTools();
        AiToolContext toolContext = new AiToolContext(memberId);

        OpenAiResponse response = openAiClient.createResponse(input, tools, null);
        int toolCallRounds = 0;

        while (toolManager.hasToolCall(response)) {
            toolManager.validateToolCallRound(++toolCallRounds);
            List<OpenAiRequest.Input> toolOutputs = toolManager.executeTools(response, toolContext);

            response = openAiClient.createResponse(toolOutputs, tools, response.id());
        }

        return OpenAiRequest.Result.from(response);
    }

    public String streamResponse(
            List<OpenAiRequest.Input> input,
            UUID memberId,
            Consumer<String> deltaConsumer
    ) {
        List<OpenAiRequest.Tool> tools = toolManager.getTools();
        AiToolContext toolContext = new AiToolContext(memberId);

        OpenAiResponse response = openAiClient.streamResponse(
                input,
                tools,
                null,
                deltaConsumer
        );
        int toolCallRounds = 0;

        while (toolManager.hasToolCall(response)) {
            toolManager.validateToolCallRound(++toolCallRounds);
            List<OpenAiRequest.Input> toolOutputs = toolManager.executeTools(response, toolContext);
            response = openAiClient.streamResponse(
                    toolOutputs,
                    tools,
                    response.id(),
                    deltaConsumer
            );
        }

        return response.id();
    }
}
