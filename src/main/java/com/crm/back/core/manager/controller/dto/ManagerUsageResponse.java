package com.crm.back.core.manager.controller.dto;

import com.crm.back.data.entity.basic.MemberEntitlement;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
@Schema(description = "매니저 사용량 및 한도 응답")
public record ManagerUsageResponse(
        @Schema(description = "이번 주 AI 사용량(1 = 0.0001 USD)", example = "12.5")
        BigDecimal aiUsage,

        @Schema(description = "AI 사용량 한도(1 = 0.0001 USD)", example = "500000")
        long aiUsageLimit,

        @Schema(description = "현재 저장된 문의 개수", example = "12")
        long contactCount,

        @Schema(description = "문의 저장 개수 한도", example = "50")
        int contactLimit
) {
    public static ManagerUsageResponse of(
            BigDecimal aiUsage,
            long contactCount,
            MemberEntitlement entitlement
    ) {
        return ManagerUsageResponse.builder()
                .aiUsage(aiUsage)
                .aiUsageLimit(entitlement.getAiUsageLimit())
                .contactCount(contactCount)
                .contactLimit(entitlement.getContactStorageLimit())
                .build();
    }
}
