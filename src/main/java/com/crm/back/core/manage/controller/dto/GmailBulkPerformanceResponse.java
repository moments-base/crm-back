package com.crm.back.core.manage.controller.dto;

import java.util.UUID;

import lombok.Builder;

@Builder
public record GmailBulkPerformanceResponse(
        int rank,
        UUID bulkMessageId,
        String title,
        String description,
        long totalSentCount,
        long openedCount,
        long repliedCount,
        double openRate,
        double replyRate,
        double performanceScore
) {
}
