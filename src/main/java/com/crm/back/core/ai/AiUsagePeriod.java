package com.crm.back.core.ai;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;

public record AiUsagePeriod(
        LocalDateTime start,
        LocalDateTime end
) {
    private static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");

    public static AiUsagePeriod currentWeek() {
        LocalDate startDate = LocalDate.now(SERVICE_ZONE)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        return new AiUsagePeriod(
                startDate.atStartOfDay(),
                startDate.plusWeeks(1).atStartOfDay()
        );
    }
}
