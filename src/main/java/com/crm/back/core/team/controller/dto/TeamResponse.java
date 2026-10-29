package com.crm.back.core.team.controller.dto;

import com.crm.back.data.entity.team.Team;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.entity.team.TeamUsagePass;
import com.crm.back.data.repository.team.PlanType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

public class TeamResponse {

    @Builder
    @Schema(description = "내 소속 팀 응답 DTO")
    public record MyTeamResponse(
            @Schema(description = "팀 고유 식별자 (UUID)")
            UUID id,

            @Schema(description = "팀 이름", example = "영업 1팀")
            String name
    ) {
        public static MyTeamResponse from(TeamMember teamMember) {
            Team team = teamMember.getTeam();
            return MyTeamResponse.builder()
                    .id(team.getId())
                    .name(team.getName())
                    .build();
        }
    }

    @Builder
    @Schema(description = "Team usage pass response")
    public record TeamUsagePassResponse(
            PlanType plan,
            LocalDateTime usableFrom,
            LocalDateTime usableUntil,
            boolean trial,
            boolean valid
    ) {
        public static TeamUsagePassResponse from(TeamUsagePass usagePass) {
            return TeamUsagePassResponse.builder()
                    .plan(usagePass.getPlan())
                    .usableFrom(usagePass.getUsableFrom())
                    .usableUntil(usagePass.getUsableUntil())
                    .trial(usagePass.isTrial())
                    .valid(usagePass.isValid())
                    .build();
        }
    }

}
