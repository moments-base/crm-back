package com.crm.back.core.manage.controller.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Builder;

@Builder
public record ManageHomeResponse(
        String timezone,
        LocalDateTime periodStart,
        long pendingReplyCount,
        long newReplyThreadCount,
        long newLeadCount,
        List<GmailPendingReplyResponse> pendingReplies
) {
}
