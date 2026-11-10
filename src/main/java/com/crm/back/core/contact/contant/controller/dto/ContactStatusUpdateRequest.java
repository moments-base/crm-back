package com.crm.back.core.contact.contant.controller.dto;

import com.crm.back.data.entity.contact.ContactStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "문의 상태 변경 요청")
public record ContactStatusUpdateRequest(
        @NotNull(message = "문의 처리 상태는 필수입니다.")
        @Schema(description = "문의 처리 상태", example = "IN_PROGRESS")
        ContactStatus status
) {
}
