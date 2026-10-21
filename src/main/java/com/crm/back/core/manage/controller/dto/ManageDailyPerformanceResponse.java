package com.crm.back.core.manage.controller.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.Builder;

@Builder
public record ManageDailyPerformanceResponse(
        String timezone,
        String cohortType,
        LocalDate from,
        LocalDate to,
        List<Day> days
) {

    @Builder
    public record Day(
            LocalDate date,
            long totalSentCount,
            long openedCount,
            long repliedCount,
            double openRate,
            double replyRate
    ) {
    }
}
