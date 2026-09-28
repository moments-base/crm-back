package com.crm.back.core.calender.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.crm.back.data.entity.calender.Calender;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "일정 응답")
public record CalenderResponse(
        UUID id,
        UUID teamId,
        CustomerInfo customerInfo,
        BasicInfo basicInfo,
        AiInfo aiInfo,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    @Builder
    @Schema(description = "일정 고객 정보")
    public record CustomerInfo(
            UUID customerId,
            String customerName
    ) {
        public static CustomerInfo from(Calender calender) {
            if (calender.getCustomer() == null) {
                return null;
            }

            return CustomerInfo.builder()
                    .customerId(calender.getCustomer().getId())
                    .customerName(calender.getCustomer().getName())
                    .build();
        }
    }

    @Builder
    @Schema(description = "일정 기본 정보")
    public record BasicInfo(
            LocalDateTime time,
            LocalDateTime endTime,
            String title,
            String content,
            boolean active
    ) {
        public static BasicInfo from(Calender calender) {
            return BasicInfo.builder()
                    .time(calender.getTime())
                    .endTime(calender.getEndTime())
                    .title(calender.getTitle())
                    .content(calender.getContent())
                    .active(calender.isActive())
                    .build();
        }
    }

    @Builder
    @Schema(description = "일정 AI 정보")
    public record AiInfo(
            String summary,
            String objectives,
            String customerStatus
    ) {
        public static AiInfo from(Calender calender) {
            if (calender.getAiSummary() == null
                    && calender.getAiObjectives() == null
                    && calender.getAiCustomerStatus() == null) {
                return null;
            }

            return AiInfo.builder()
                    .summary(calender.getAiSummary())
                    .objectives(calender.getAiObjectives())
                    .customerStatus(calender.getAiCustomerStatus())
                    .build();
        }
    }

    public static CalenderResponse from(Calender calender) {
        return CalenderResponse.builder()
                .id(calender.getId())
                .teamId(calender.getTeam().getId())
                .customerInfo(CustomerInfo.from(calender))
                .basicInfo(BasicInfo.from(calender))
                .aiInfo(AiInfo.from(calender))
                .createdAt(calender.getCreatedAt())
                .updatedAt(calender.getUpdatedAt())
                .build();
    }
}
