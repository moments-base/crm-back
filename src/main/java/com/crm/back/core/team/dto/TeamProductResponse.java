package com.crm.back.core.team.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.crm.back.data.entity.team.TeamProduct;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "팀 제품 응답")
public record TeamProductResponse(
        @Schema(description = "팀 제품 고유 식별자") UUID id,
        @Schema(description = "소속 팀 고유 식별자") UUID teamId,
        @Schema(description = "제품 요약") String summary,
        @Schema(description = "생성일시") LocalDateTime createdAt,
        @Schema(description = "수정일시") LocalDateTime updatedAt
) {
    public static TeamProductResponse from(TeamProduct teamProduct) {
        return new TeamProductResponse(
                teamProduct.getId(),
                teamProduct.getTeam().getId(),
                teamProduct.getSummary(),
                teamProduct.getCreatedAt(),
                teamProduct.getUpdatedAt()
        );
    }
}
