package com.crm.back.core.customer.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public class CustomerMemoRequest {

    @Schema(description = "고객 메모 등록 요청")
    public record Create(
            @NotBlank(message = "메모 내용은 필수입니다.")
            @Schema(description = "메모 내용", example = "다음 주 화요일에 견적서 전달 예정")
            String content
    ) {
    }

    @Schema(description = "고객 메모 수정 요청")
    public record Update(
            @NotBlank(message = "메모 내용은 필수입니다.")
            @Schema(description = "수정할 메모 내용", example = "다음 주 수요일에 견적서 전달 예정")
            String content
    ) {
    }

    private CustomerMemoRequest() {
    }
}
