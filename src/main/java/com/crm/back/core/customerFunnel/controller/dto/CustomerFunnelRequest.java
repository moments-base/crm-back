package com.crm.back.core.customerFunnel.controller.dto;

import java.time.LocalDate;
import java.util.UUID;

import com.crm.back.data.entity.customerFunnel.CustomerFunnelPriority;
import com.crm.back.data.entity.customerFunnel.CustomerFunnelStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class CustomerFunnelRequest {

    private CustomerFunnelRequest() {
    }

    @Schema(description = "고객 퍼널 등록 요청")
    public record Create(
            @NotNull(message = "고객 ID는 필수입니다.")
            @Schema(description = "고객 ID") UUID customerId,

            @NotBlank(message = "퍼널 기회/활동명은 필수입니다.")
            @Schema(description = "퍼널 활동명", example = "신규 엔터프라이즈 온보딩") String title,

            @Schema(description = "목표/전환 예정일", example = "2026-10-31") LocalDate targetDate,

            @NotNull(message = "우선순위는 필수입니다.")
            @Schema(description = "우선순위", example = "HIGH") CustomerFunnelPriority priority,

            @NotNull(message = "퍼널 단계는 필수입니다.")
            @Schema(description = "퍼널 단계", example = "POTENTIAL") CustomerFunnelStatus status,

            @Schema(description = "퍼널 요약") String summary
    ) {
    }

    @Schema(description = "고객 퍼널 수정 요청")
    public record Update(
            @NotNull(message = "고객 ID는 필수입니다.")
            @Schema(description = "고객 ID") UUID customerId,

            @NotBlank(message = "퍼널 기회/활동명은 필수입니다.")
            @Schema(description = "퍼널 활동명") String title,

            @Schema(description = "목표/전환 예정일") LocalDate targetDate,

            @NotNull(message = "우선순위는 필수입니다.")
            @Schema(description = "우선순위") CustomerFunnelPriority priority,

            @NotNull(message = "퍼널 단계는 필수입니다.")
            @Schema(description = "퍼널 단계") CustomerFunnelStatus status,

            @Schema(description = "퍼널 요약") String summary
    ) {
    }
}
