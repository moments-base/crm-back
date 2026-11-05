package com.crm.back.core.ai.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiChatRequest(
        @NotBlank(message = "메시지 내용은 필수입니다.")
        @Size(max = 10000, message = "메시지 내용은 10,000자를 초과할 수 없습니다.")
        String message
) {
}
