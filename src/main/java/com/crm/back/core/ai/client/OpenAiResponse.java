package com.crm.back.core.ai.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record OpenAiResponse(
        String id,
        String model,
        List<OutputItem> output,
        Usage usage
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Builder
    public record OutputItem(
            String type,
            List<OutputContent> content,
            @JsonProperty("call_id") String callId,
            String name,
            String arguments
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Builder
    public record OutputContent(
            String type,
            String text
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Builder
    public record Usage(
            @JsonProperty("input_tokens") long inputTokens,
            @JsonProperty("input_tokens_details") InputTokenDetails inputTokenDetails,
            @JsonProperty("output_tokens") long outputTokens,
            @JsonProperty("output_tokens_details") OutputTokenDetails outputTokenDetails,
            @JsonProperty("total_tokens") long totalTokens
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Builder
    public record InputTokenDetails(
            @JsonProperty("cached_tokens") long cachedTokens,
            @JsonProperty("cache_write_tokens") long cacheWriteTokens
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Builder
    public record OutputTokenDetails(
            @JsonProperty("reasoning_tokens") long reasoningTokens
    ) {
    }
}
