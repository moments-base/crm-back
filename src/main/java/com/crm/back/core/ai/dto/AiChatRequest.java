package com.crm.back.core.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI 요청 DTO")
public class AiChatRequest {

    @Schema(description = "AI에게 전달할 메시지 (기본값: hello)", example = "hello")
    private String message;
}
