package com.crm.back.core.ai.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record OpenAiResponse(
        String id,
        List<OutputItem> output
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
}
