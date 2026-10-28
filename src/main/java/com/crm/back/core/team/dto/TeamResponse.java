package com.crm.back.core.team.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.crm.back.data.entity.team.Team;
import com.crm.back.data.entity.team.TeamUsagePass;
import com.crm.back.data.repository.team.PlanType;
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
    @Builder
    @Schema(description = "팀 이용권 정보 응답 DTO")
    public record PlanResponse(
            @Schema(description = "현재 플랜") PlanType plan,
            @Schema(description = "이용 가능 만료 시각") LocalDateTime usableUntil,
            @Schema(description = "체험 이용권 여부") boolean trial,
            @Schema(description = "현재 이용 가능 여부") boolean valid
    ) {
        public static PlanResponse from(TeamUsagePass usagePass) {
            return PlanResponse.builder()
                    .plan(usagePass.getPlan())
                    .usableUntil(usagePass.getUsableUntil())
                    .trial(usagePass.isTrial())
                    .valid(usagePass.isValid())
                    .build();
        }
    }
}
