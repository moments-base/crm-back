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
@Schema(description = "AI 응답 DTO")
public class AiHelloResponse {

    @Schema(description = "입력 프롬프트", example = "hello")
    private String prompt;

    @Schema(description = "AI 응답 메시지", example = "Hello! How can I assist you today?")
    private String response;

    @Schema(description = "사용된 모델", example = "gpt-4o-mini")
    private String model;
}
