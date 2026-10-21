package com.crm.back.core.manage.controller.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.Builder;

@Builder
public record ManageWeeklyPerformanceResponse(
        String timezone,
        String cohortType,
        LocalDate from,
        LocalDate to,
        List<Week> weeks
) {

    @Builder
    public record Week(
            LocalDate weekStart,
            LocalDate weekEnd,
            long totalSentCount,
            long openedCount,
            long repliedCount,
            double openRate,
            double replyRate
    ) {
    }
}
