package com.crm.back.core.contact.key.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "문의 키 생성 요청")
public record ContactKeyCreateRequest(
        @NotBlank(message = "키 이름은 필수입니다.")
        @Size(max = 100, message = "키 이름은 100자 이하여야 합니다.")
        @Schema(description = "키를 구분하기 위한 이름", example = "웹사이트 문의 연동")
        String name
) {
}
