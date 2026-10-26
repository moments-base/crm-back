package com.crm.back.core.customer.agentManager;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Deprecated(since = "26.10.27")
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "고객 AI 요약 파싱 결과 DTO")
public record CustomerAiSummaryResult(
        @Schema(description = "고객에 대한 1~2줄 핵심 간단 요약", example = "레거시 시스템 교체에 높은 관심을 보이며 예산 승인 대기 중인 고객이에요.")
        String summary,

        @Schema(description = "고객의 주요 니즈 및 논의된 핵심 내용", example = "기존 레거시 CRM 대체 및 실시간 협업 기능 요구")
        String keyNeeds,

        @Schema(description = "현재 진행 상황 및 최신 상태", example = "1, 2차 미팅 완료 및 예산 승인 대기 중")
        String progress,

        @Schema(description = "향후 후속 조치 및 주의점", example = "다음 주 월요일 세부 견적서 및 도입 일정표 전달 필요")
        String nextAction
) {
}
