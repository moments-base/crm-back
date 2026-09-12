package com.crm.back.core.customer.dto;

import com.crm.back.data.entity.Customer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "고객 상세 응답 DTO")
public class CustomerResponse {

    @Schema(description = "고객 고유 식별자 (UUID)")
    private UUID id;

    @Schema(description = "소속 팀 고유 식별자 (UUID)")
    private UUID teamId;

    @Schema(description = "소속 팀 이름", example = "영업 1팀")
    private String teamName;

    @Schema(description = "회사명", example = "넥스트소프트")
    private String companyName;

    @Schema(description = "고객/담당자 이름", example = "홍길동")
    private String name;

    @Schema(description = "이메일 주소", example = "gildong@nextsoft.com")
    private String email;

    @Schema(description = "휴대전화 번호", example = "010-1234-5678")
    private String phone;

    @Schema(description = "고객 특이사항 및 메모", example = "B2B 솔루션 도입 검토")
    private String memo;

    @Schema(description = "생성일시")
    private LocalDateTime createdAt;

    @Schema(description = "수정일시")
    private LocalDateTime updatedAt;

    public static CustomerResponse from(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .teamId(customer.getTeam() != null ? customer.getTeam().getId() : null)
                .teamName(customer.getTeam() != null ? customer.getTeam().getName() : null)
                .companyName(customer.getCompanyName())
                .name(customer.getName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .memo(customer.getMemo())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }
}

