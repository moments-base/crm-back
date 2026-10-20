package com.crm.back.core.customer.controller.dto;

import com.crm.back.data.entity.customer.CustomerFunnelStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

public class CustomerRequest {

    @Builder
    @Schema(description = "고객 등록 요청 DTO")
    public record CustomerCreateRequest(
            @Schema(description = "고객 이름", example = "홍길동") String name,
            @Schema(description = "소속", example = "넥스트소프트") String affiliation,
            @Schema(description = "이메일 주소", example = "gildong@nextsoft.com") String email,
            @Schema(description = "전화번호", example = "010-1234-5678") String phoneNumber,
            @Schema(description = "고객 요약", example = "제품 데모 시연 후 긍정적인 반응 보임") String summary,
            @Schema(description = "고객 퍼널 단계", example = "POTENTIAL") CustomerFunnelStatus funnelStatus) {
    }

    @Builder
    @Schema(description = "고객 수정 요청 DTO")
    public record CustomerUpdateRequest(
            @Schema(description = "수정할 고객 이름", example = "홍길동") String name,
            @Schema(description = "수정할 소속", example = "(주)넥스트소프트") String affiliation,
            @Schema(description = "수정할 이메일", example = "gildong.hong@nextsoft.com") String email,
            @Schema(description = "수정할 전화번호", example = "010-9876-5432") String phoneNumber,
            @Schema(description = "수정할 고객 요약", example = "최종 제안서 전달 완료") String summary,
            @Schema(description = "고객 퍼널 단계", example = "ACTIVE") CustomerFunnelStatus funnelStatus) {
    }

    @Builder
    @Schema(description = "고객 퍼널 단계 수정 요청 DTO")
    public record CustomerFunnelUpdateRequest(
            @NotNull(message = "고객 퍼널 단계는 필수입니다.")
            @Schema(description = "변경할 고객 퍼널 단계", example = "INTERESTED")
            CustomerFunnelStatus funnelStatus) {
    }
}
