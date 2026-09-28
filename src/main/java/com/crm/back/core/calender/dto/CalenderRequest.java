package com.crm.back.core.calender.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class CalenderRequest {

    private CalenderRequest() {
    }

    @Schema(description = "일정 생성 요청")
    public record Create(
            @NotNull(message = "시작 일시는 필수입니다.")
            @Schema(example = "2026-10-01T10:00:00") LocalDateTime time,

            @Schema(description = "종료 일시", example = "2026-10-01T11:00:00") LocalDateTime endTime,

            @Schema(description = "연결할 고객 ID") UUID customerId,

            @NotBlank(message = "제목은 필수입니다.")
            @Schema(example = "고객 미팅") String title,

            @NotBlank(message = "내용은 필수입니다.")
            @Schema(example = "신규 계약 관련 미팅") String content
    ) {
    }

    @Schema(description = "일정 수정 요청")
    public record Update(
            @NotNull(message = "시작 일시는 필수입니다.") LocalDateTime time,
            LocalDateTime endTime,
            UUID customerId,
            @NotBlank(message = "제목은 필수입니다.") String title,
            @NotBlank(message = "내용은 필수입니다.") String content
    ) {
    }

    @Schema(description = "일정 AI 데이터 수정 요청")
    public record UpdateAiData(
            @Schema(description = "AI 요약") String aiSummary,
            @Schema(description = "AI 목적") String aiObjectives,
            @Schema(description = "AI 고객 상태") String aiCustomerStatus
    ) {
    }
}
