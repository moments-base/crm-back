package com.crm.back.core.contact.contant.controller.dto;

import com.crm.back.data.entity.contact.ContactStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;

@Schema(description = "문의 수정 요청")
public record ContactUpdateRequest(
        @NotBlank(message = "문의 채널은 필수입니다.")
        @Size(max = 255, message = "문의 채널은 255자 이하여야 합니다.")
        @Schema(description = "문의가 발생한 채널", example = "EMAIL")
        String source,

        @NotBlank(message = "문의 내용은 필수입니다.")
        @Schema(description = "실제 문의 내용")
        String content,

        @Size(max = 255, message = "외부 문의 ID는 255자 이하여야 합니다.")
        @Schema(description = "외부 플랫폼의 문의 ID")
        String externalId,

        @NotNull(message = "문의 처리 상태는 필수입니다.")
        @Schema(description = "문의 처리 상태", example = "IN_PROGRESS")
        ContactStatus status,

        @Schema(description = "문의 고객 식별 정보")
        Map<String, Object> customer,

        @Schema(description = "문의별 추가 정보")
        Map<String, Object> metadata,

        @Schema(description = "외부 플랫폼의 원본 데이터")
        Map<String, Object> rawData
) {
}
