package com.crm.back.core.sale.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.crm.back.data.entity.customer.SalePriority;
import com.crm.back.data.entity.customer.SaleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class SaleRequest {

    private SaleRequest() {
    }

    @Schema(description = "영업 기회 등록 요청")
    public record Create(
            @NotNull(message = "고객 ID는 필수입니다.")
            @Schema(description = "고객 ID") UUID customerId,

            @NotBlank(message = "영업 기회명은 필수입니다.")
            @Schema(description = "영업 기회명", example = "CRM 전사 도입") String title,

            @NotNull(message = "예상 계약 금액은 필수입니다.")
            @DecimalMin(value = "0", message = "예상 계약 금액은 0 이상이어야 합니다.")
            @Schema(description = "예상 계약 금액", example = "48000000") BigDecimal amount,

            @NotBlank(message = "통화 코드는 필수입니다.")
            @Size(max = 3, message = "통화 코드는 3자 이하여야 합니다.")
            @Schema(description = "통화 코드", example = "KRW") String currency,

            @NotNull(message = "마감 예정일은 필수입니다.")
            @Schema(description = "마감 예정일", example = "2026-09-23") LocalDate deadline,

            @NotNull(message = "우선순위는 필수입니다.")
            @Schema(description = "우선순위", example = "HIGH") SalePriority priority,

            @NotNull(message = "영업 단계는 필수입니다.")
            @Schema(description = "영업 단계", example = "LEAD") SaleStatus status,

            @Schema(description = "영업 요약") String summary
    ) {
    }

    @Schema(description = "영업 기회 수정 요청")
    public record Update(
            @NotNull(message = "고객 ID는 필수입니다.")
            @Schema(description = "고객 ID") UUID customerId,

            @NotBlank(message = "영업 기회명은 필수입니다.")
            @Schema(description = "영업 기회명") String title,

            @NotNull(message = "예상 계약 금액은 필수입니다.")
            @DecimalMin(value = "0", message = "예상 계약 금액은 0 이상이어야 합니다.")
            @Schema(description = "예상 계약 금액") BigDecimal amount,

            @NotBlank(message = "통화 코드는 필수입니다.")
            @Size(max = 3, message = "통화 코드는 3자 이하여야 합니다.")
            @Schema(description = "통화 코드") String currency,

            @NotNull(message = "마감 예정일은 필수입니다.")
            @Schema(description = "마감 예정일") LocalDate deadline,

            @NotNull(message = "우선순위는 필수입니다.")
            @Schema(description = "우선순위") SalePriority priority,

            @NotNull(message = "영업 단계는 필수입니다.")
            @Schema(description = "영업 단계") SaleStatus status,

            @Schema(description = "영업 요약") String summary
    ) {
    }
}
