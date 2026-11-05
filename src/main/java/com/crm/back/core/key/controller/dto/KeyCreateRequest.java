package com.crm.back.core.key.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Schema(description = "문의 키 생성 요청")
public record KeyCreateRequest(
        @NotBlank(message = "키 이름은 필수입니다.")
        @Size(max = 100, message = "키 이름은 100자 이하여야 합니다.")
        @Schema(description = "키를 구분하기 위한 이름", example = "웹사이트 문의 연동")
        String name,

        @Future(message = "만료 시각은 현재보다 이후여야 합니다.")
        @Schema(description = "키 만료 시각, null이면 만료되지 않음")
        LocalDateTime until
) {
}
