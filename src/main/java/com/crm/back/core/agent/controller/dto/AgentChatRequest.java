package com.crm.back.core.agent.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Schema(description = "AI 에이전트 채팅 요청")
public record AgentChatRequest(
        @NotBlank(message = "메시지는 필수입니다.")
        @Schema(description = "사용자 메시지", example = "최근 문의를 요약해줘")
        String message,

        @Valid
        @Schema(description = "이전 대화 내용")
        List<PreviousMessage> previousMessages
) {

    public record PreviousMessage(
            @NotNull(message = "이전 메시지 역할은 필수입니다.")
            @Schema(description = "메시지 작성자 역할", example = "user")
            AgentMessageRole role,

            @NotBlank(message = "이전 메시지 내용은 필수입니다.")
            @Schema(description = "이전 메시지 내용")
            String content
    ) {
    }
}
