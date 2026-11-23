package com.crm.back.core.mail.controller.dto;

import com.crm.back.data.repository.mail.MailCampaignStats;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "메일 캠페인별 발송 및 열람 통계")
public record MailCampaignResponse(
        UUID id,
        String title,
        @Schema(description = "발송한 메일 본문 HTML")
        String content,
        LocalDateTime createdAt,
        long sentCount,
        long trackedCount,
        @Schema(description = "한 번 이상 열람된 메일의 개수")
        long openedCount
) {
    public static MailCampaignResponse from(MailCampaignStats stats) {
        return new MailCampaignResponse(
                stats.id(),
                stats.title(),
                stats.content(),
                stats.createdAt(),
                stats.sentCount(),
                stats.trackedCount(),
                stats.openedCount()
        );
    }
}
