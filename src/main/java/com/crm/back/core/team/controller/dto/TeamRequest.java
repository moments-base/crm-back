package com.crm.back.core.team.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public final class TeamRequest {

    private TeamRequest() {
    }

    @Schema(description = "팀명 수정 요청")
    public record UpdateName(
            @NotBlank(message = "팀명은 필수 입력 항목입니다.")
            @Schema(description = "수정할 팀명", example = "영업 1팀")
            String name
    ) {
    }
}
