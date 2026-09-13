package com.crm.back.core.customer.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

public class CustomerRequest {

        @Builder
        @Schema(description = "고객 등록 요청 DTO")
        public record CustomerCreateRequest(
                        @NotNull(message = "소속 팀은 필수 입력 항목입니다.") @Schema(description = "소속 팀 고유 식별자 (UUID)") UUID teamId,

                        @NotBlank(message = "고객 이름은 필수 입력 항목입니다.") @Schema(description = "고객 이름", example = "홍길동") String name,

                        @Schema(description = "소속", example = "넥스트소프트") String affiliation,

                        @Schema(description = "이메일 주소", example = "gildong@nextsoft.com") String email,

                        @Schema(description = "전화번호", example = "010-1234-5678") String phoneNumber,

                        @Schema(description = "고객 요약", example = "제품 데모 시연 후 긍정적인 반응 보임") String summary) {
        }

        @Builder
        @Schema(description = "고객 수정 요청 DTO")
        public record CustomerUpdateRequest(
                        @NotBlank(message = "고객 이름은 필수 입력 항목입니다.") @Schema(description = "수정할 고객 이름", example = "홍길동") String name,

                        @Schema(description = "수정할 소속", example = "(주)넥스트소프트") String affiliation,

                        @Schema(description = "수정할 이메일", example = "gildong.hong@nextsoft.com") String email,

                        @Schema(description = "수정할 전화번호", example = "010-9876-5432") String phoneNumber,

                        @Schema(description = "수정할 고객 요약", example = "최종 제안서 전달 완료") String summary) {
        }
}
