package com.crm.back.core.customer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import com.crm.back.core.customer.promptManager.CustomerAiSummaryResult;

public class CustomerAiResponse {
    @Builder
    @Schema(description = "고객 AI 요약 응답 DTO")
    public record CustomerAiSummaryResponse(
            @Schema(description = "주요 니즈 및 논의된 내용", example = "기존 레거시 CRM 대체 및 실시간 협업 기능 요구") String keyNeeds,
            @Schema(description = "진행 상황", example = "1, 2차 미팅 완료 및 예산 승인 대기 중") String progress,
            @Schema(description = "후속 조치 및 주의점", example = "다음 주 월요일 세부 견적서 및 도입 일정표 전달 필요") String nextAction) {
        public static CustomerAiSummaryResponse of(CustomerAiSummaryResult result) {
            return CustomerAiSummaryResponse.builder()
                    .keyNeeds(result.keyNeeds())
                    .progress(result.progress())
                    .nextAction(result.nextAction())
                    .build();
        }
    }
}
