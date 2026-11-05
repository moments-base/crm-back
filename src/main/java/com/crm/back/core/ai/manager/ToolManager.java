package com.crm.back.core.ai.manager;

import com.crm.back.config.exception.AiIntegrationException;
import com.crm.back.core.ai.client.OpenAiRequest;
import com.crm.back.core.ai.client.OpenAiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ToolManager {

    private static final String FUNCTION_CALL_TYPE = "function_call";
    private static final String FUNCTION_CALL_OUTPUT_TYPE = "function_call_output";
    private static final int MAX_TOOL_CALL_ROUNDS = 3;

    private final ToolProvider toolProvider;

    public List<OpenAiRequest.Tool> getTools() {
        return toolProvider.getTools();
    }

    public boolean hasToolCall(OpenAiResponse response) {
        return response != null
                && response.output() != null
                && response.output().stream()
                .anyMatch(output -> FUNCTION_CALL_TYPE.equals(output.type()));
    }

    public List<OpenAiRequest.Input> executeTools(OpenAiResponse response, AiToolContext context) {
        return response.output().stream()
                .filter(output -> FUNCTION_CALL_TYPE.equals(output.type()))
                .map(output -> executeTool(output, context))
                .map(output -> (OpenAiRequest.Input) output)
                .toList();
    }

    public void validateToolCallRound(int toolCallRound) {
        if (toolCallRound > MAX_TOOL_CALL_ROUNDS) {
            throw new AiIntegrationException("AI 도구 기능 호출 횟수가 제한을 초과했습니다.");
        }
    }

    private OpenAiRequest.FunctionCallOutput executeTool(
            OpenAiResponse.OutputItem functionCall,
            AiToolContext context
    ) {
        String output = toolProvider.execute(functionCall.name(), functionCall.arguments(), context);
        return OpenAiRequest.FunctionCallOutput.builder()
                .type(FUNCTION_CALL_OUTPUT_TYPE)
                .callId(functionCall.callId())
                .output(output)
                .build();
    }
}
