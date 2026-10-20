package com.crm.back.core.manage.controller.dto;

import lombok.Builder;

@Builder
public record GmailManageSummaryResponse(
        long totalSentCount,
        long openedCount,
        long repliedCount
) {
}
