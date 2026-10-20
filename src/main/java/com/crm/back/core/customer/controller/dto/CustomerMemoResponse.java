package com.crm.back.core.customer.controller.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.crm.back.data.entity.customer.CustomerMemo;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "고객 메모 응답")
public record CustomerMemoResponse(
        @Schema(description = "메모 ID") UUID id,
        @Schema(description = "고객 ID") UUID customerId,
        @Schema(description = "메모 내용") String content,
        @Schema(description = "작성 일시") LocalDateTime createdAt,
        @Schema(description = "수정 일시") LocalDateTime updatedAt
) {
    public static CustomerMemoResponse from(CustomerMemo memo) {
        return new CustomerMemoResponse(
                memo.getId(),
                memo.getCustomer().getId(),
                memo.getContent(),
                memo.getCreatedAt(),
                memo.getUpdatedAt()
        );
    }
}
