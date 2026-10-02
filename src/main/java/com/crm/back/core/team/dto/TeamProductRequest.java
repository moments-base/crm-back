package com.crm.back.core.team.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public final class TeamProductRequest {

    private TeamProductRequest() {
    }

    @Schema(description = "팀 제품 등록 요청")
    public record Create(
            @NotBlank(message = "제품 요약은 필수 입력 항목입니다.")
            @Schema(description = "제품 요약", example = "영업 활동과 고객 관리를 통합하는 CRM 솔루션")
            String summary
    ) {
    }

    @Schema(description = "팀 제품 수정 요청")
    public record Update(
            @NotBlank(message = "제품 요약은 필수 입력 항목입니다.")
            @Schema(description = "수정할 제품 요약", example = "중소기업을 위한 클라우드 CRM 솔루션")
            String summary
    ) {
    }
}
