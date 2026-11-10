package com.crm.back.core.ai.client;

import com.crm.back.config.exception.AiIntegrationException;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record OpenAiRequest(
        String model,
        String instructions,
        List<Input> input,
        boolean store,
        List<Tool> tools,
        @JsonProperty("previous_response_id") String previousResponseId,
        Boolean stream
) {
    public sealed interface Input permits Message, FunctionCallOutput {
    }

    @Builder
    public record Message(String role, String content) implements Input {
    }

    @Builder
    public record FunctionCallOutput(
            String type,
            @JsonProperty("call_id") String callId,
            String output
    ) implements Input {
    }

    @Builder
    public record Tool(
            String type,
            String name,
            String description,
            Map<String, Object> parameters,
            boolean strict
    ) {
    }

    @Builder
    public record Result(String responseId, String message) {
        public static Result from(OpenAiResponse response) {
            if (response == null || response.output() == null) {
                throw new AiIntegrationException("OpenAI 응답이 비어 있습니다.");
            }

            String text = response.output().stream()
                    .filter(Objects::nonNull)
                    .filter(output -> "message".equals(output.type()))
                    .filter(output -> output.content() != null)
                    .flatMap(output -> output.content().stream())
                    .filter(Objects::nonNull)
                    .filter(content -> "output_text".equals(content.type()))
                    .map(OpenAiResponse.OutputContent::text)
                    .filter(StringUtils::hasText)
                    .collect(Collectors.joining());

            if (!StringUtils.hasText(text)) {
                throw new AiIntegrationException("OpenAI 응답에서 답변 내용을 찾을 수 없습니다.");
            }

            return Result.builder()
                    .responseId(response.id())
                    .message(text)
                    .build();
        }
    }
}
