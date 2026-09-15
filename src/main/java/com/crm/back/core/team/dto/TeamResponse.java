package com.crm.back.core.team.dto;

import java.util.UUID;

import com.crm.back.data.entity.basic.Team;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

public class TeamResponse {

    @Builder
    @Schema(description = "내 소속 팀 응답 DTO")
    public record MyTeamResponse(
            @Schema(description = "팀 고유 식별자 (UUID)")
            UUID id,

            @Schema(description = "팀 이름", example = "영업 1팀")
            String name
    ) {
        public static MyTeamResponse from(Team team) {
            return MyTeamResponse.builder()
                    .id(team.getId())
                    .name(team.getName())
                    .build();
        }
    }
}
