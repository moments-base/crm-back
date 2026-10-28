package com.crm.back.core.team.dto;

import com.crm.back.data.entity.team.TeamUsagePass;
import com.crm.back.data.repository.team.PlanType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;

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
