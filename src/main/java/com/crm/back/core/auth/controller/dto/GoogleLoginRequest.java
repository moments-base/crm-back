package com.crm.back.core.auth.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
@Schema(description = "구글 소셜 로그인 요청 DTO")
public record GoogleLoginRequest(
        @NotBlank(message = "Google 인가 코드는 필수입니다.")
        @Schema(description = "Google OAuth2 인가 코드 (Authorization Code)", example = "4/0AeanS0...")
        String code,

        @NotBlank(message = "리다이렉트 URI는 필수입니다.")
        @Schema(description = "사용된 Redirect URI", example = "http://localhost:3000/auth/callback")
        String redirectUri
) {
}
