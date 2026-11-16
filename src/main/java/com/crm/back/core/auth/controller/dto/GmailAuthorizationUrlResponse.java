package com.crm.back.core.auth.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Gmail 전송 권한 요청 URL 응답")
public record GmailAuthorizationUrlResponse(
        @Schema(description = "사용자를 이동시킬 Google OAuth 동의 화면 URL")
        String authorizationUrl
) {
}
