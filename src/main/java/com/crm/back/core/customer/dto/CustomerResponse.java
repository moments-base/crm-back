package com.crm.back.core.customer.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.crm.back.data.entity.customer.Customer;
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

            @Schema(description = "생성일시") LocalDateTime createdAt,

            @Schema(description = "수정일시") LocalDateTime updatedAt) {
        public static CustomerDetailResponse from(Customer customer) {
            return CustomerDetailResponse.builder()
                    .id(customer.getId())
                    .name(customer.getName())
                    .affiliation(customer.getAffiliation())
                    .email(customer.getEmail())
                    .phoneNumber(customer.getPhoneNumber())
                    .summary(customer.getSummary())
                    .createdAt(customer.getCreatedAt())
                    .updatedAt(customer.getUpdatedAt())
                    .build();
        }
    }

    @Builder
    @Schema(description = "고객 AI 요약 응답 DTO")
    public record CustomerAiSummaryResponse(
            @Schema(description = "고객 고유 식별자 (UUID)") UUID customerId,
            @Schema(description = "고객 이름", example = "홍길동") String name,
            @Schema(description = "기존 고객 요약", example = "B2B 솔루션 도입 검토") String previousSummary,
            @Schema(description = "AI 생성 요약", example = "고객은 B2B 솔루션에 관심이 많으며 추가 상담이 예정되어 있습니다.") String summary) {
        public static CustomerAiSummaryResponse of(Customer customer, String summary) {
            return CustomerAiSummaryResponse.builder()
                    .customerId(customer.getId())
                    .name(customer.getName())
                    .previousSummary(customer.getSummary())
                    .summary(summary)
                    .build();
        }
    }
}
