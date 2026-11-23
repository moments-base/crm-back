package com.crm.back.data.repository.mail;

import java.time.LocalDateTime;
import java.util.UUID;

public record MailCampaignStats(
        UUID id,
        String title,
        String content,
        LocalDateTime createdAt,
        long sentCount,
        long trackedCount,
        long openedCount
) {
}
