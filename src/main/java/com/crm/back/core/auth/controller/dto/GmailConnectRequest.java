package com.crm.back.core.auth.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
@Schema(description = "Gmail 전송 권한 연동 요청")
public record GmailConnectRequest(
        @NotBlank(message = "Google 인가 코드는 필수입니다.")
        String code,

        @NotBlank(message = "OAuth state는 필수입니다.")
        String state
) {
}
