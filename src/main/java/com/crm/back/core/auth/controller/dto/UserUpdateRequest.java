package com.crm.back.core.auth.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "사용자 정보 수정 요청")
public record UserUpdateRequest(
        @NotBlank(message = "사용자 이름은 필수입니다.")
        @Size(max = 255, message = "사용자 이름은 255자 이하여야 합니다.")
        @Schema(description = "사용자 이름", example = "홍길동")
        String name,

        @Size(max = 255, message = "프로필 이미지 URL은 255자 이하여야 합니다.")
        @Schema(description = "프로필 이미지 URL")
        String picture
) {
}
