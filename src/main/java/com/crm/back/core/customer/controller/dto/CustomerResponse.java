package com.crm.back.core.customer.controller.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customer.CustomerAiSummary;
import com.crm.back.data.entity.customer.CustomerFunnelStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

public class CustomerResponse {

    @Builder
    @Schema(description = "고객 목록 응답 DTO")
    public record CustomerListResponse(
            @Schema(description = "고객 고유 식별자 (UUID)") UUID id,

            @Schema(description = "소속 팀 고유 식별자 (UUID)") UUID teamId,

            @Schema(description = "소속 팀 이름", example = "영업 1팀") String teamName,

            @Schema(description = "고객 이름", example = "홍길동") String name,

            @Schema(description = "소속", example = "넥스트소프트") String affiliation,

            @Schema(description = "이메일 주소", example = "gildong@nextsoft.com") String email,

            @Schema(description = "전화번호", example = "010-1234-5678") String phoneNumber,

            @Schema(description = "고객 퍼널 단계") CustomerFunnelStatus funnelStatus,

            @Schema(description = "생성일시") LocalDateTime createdAt) {
        public static CustomerListResponse from(Customer customer) {
            return CustomerListResponse.builder()
                    .id(customer.getId())
                    .teamId(customer.getTeam().getId())
                    .teamName(customer.getTeam().getName())
                    .name(customer.getName())
                    .affiliation(customer.getAffiliation())
                    .email(customer.getEmail())
                    .phoneNumber(customer.getPhoneNumber())
                    .funnelStatus(customer.getFunnelStatus())
                    .createdAt(customer.getCreatedAt())
                    .build();
        }
    }

    @Builder
    @Schema(description = "고객 상세 응답 DTO")
    public record CustomerDetailResponse(
            @Schema(description = "고객 고유 식별자 (UUID)") UUID id,

            @Schema(description = "고객 이름", example = "홍길동") String name,

            @Schema(description = "소속", example = "넥스트소프트") String affiliation,

            @Schema(description = "이메일 주소", example = "gildong@nextsoft.com") String email,

            @Schema(description = "전화번호", example = "010-1234-5678") String phoneNumber,

            @Schema(description = "고객 요약", example = "B2B 솔루션 도입 검토") String summary,

            @Schema(description = "고객 퍼널 단계") CustomerFunnelStatus funnelStatus,

            @Schema(description = "AI 요약 정보") CustomerAiSummaryResponse aiSummary,

            @Schema(description = "생성일시") LocalDateTime createdAt,

            @Schema(description = "수정일시") LocalDateTime updatedAt) {

        @Builder
        @Schema(description = "AI 요약 정보")
        public record CustomerAiSummaryResponse(
                @Schema(description = "AI 간단 요약") String aiSummary,
                @Schema(description = "AI 주요 니즈") String aiSummaryKeyNeeds,
                @Schema(description = "AI 진행 상황") String aiSummaryProgress,
                @Schema(description = "AI 후속 조치") String aiSummaryNextAction) {
            public static CustomerAiSummaryResponse from(CustomerAiSummary customerAiSummary) {
                if (customerAiSummary == null) {
                    return null;
                }
                return CustomerAiSummaryResponse.builder()
                        .aiSummary(customerAiSummary.getSummary())
                        .aiSummaryKeyNeeds(customerAiSummary.getKeyNeeds())
                        .aiSummaryProgress(customerAiSummary.getProgress())
                        .aiSummaryNextAction(customerAiSummary.getNextAction())
                        .build();
            }
        }

        public static CustomerDetailResponse from(Customer customer) {
            CustomerAiSummary latestAiSummary = (customer.getAiSummaries() != null && !customer.getAiSummaries().isEmpty())
                    ? customer.getAiSummaries().get(0)
                    : null;

            return CustomerDetailResponse.builder()
                    .id(customer.getId())
                    .name(customer.getName())
                    .affiliation(customer.getAffiliation())
                    .email(customer.getEmail())
                    .phoneNumber(customer.getPhoneNumber())
                    .summary(customer.getSummary())
                    .funnelStatus(customer.getFunnelStatus())
                    .aiSummary(CustomerAiSummaryResponse.from(latestAiSummary))
                    .createdAt(customer.getCreatedAt())
                    .updatedAt(customer.getUpdatedAt())
                    .build();
        }
    }

    @Builder
    @Schema(description = "고객 퍼널 단계 응답 DTO")
    public record CustomerFunnelResponse(
            @Schema(description = "고객 ID") UUID customerId,
            @Schema(description = "고객 이름") String name,
            @Schema(description = "현재 고객 퍼널 단계") CustomerFunnelStatus funnelStatus) {

        public static CustomerFunnelResponse from(Customer customer) {
            return CustomerFunnelResponse.builder()
                    .customerId(customer.getId())
                    .name(customer.getName())
                    .funnelStatus(customer.getFunnelStatus())
                    .build();
        }
    }

}
