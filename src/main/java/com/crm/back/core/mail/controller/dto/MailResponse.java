package com.crm.back.core.mail.controller.dto;

import com.crm.back.data.entity.mail.Mail;
import com.crm.back.data.entity.mail.MailCampaign;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Schema(description = "수신자별 발송 메일")
public record MailResponse(
        String id,
        UUID campaignId,
        String to,
        List<String> cc,
        List<String> bcc,
        String subject,
        String bodyHtml,
        int viewCount,
        LocalDateTime sentAt
) {
    public static MailResponse from(Mail mail) {
        MailCampaign campaign = mail.getCampaign();
        return new MailResponse(
                mail.getId(),
                campaign.getId(),
                mail.getTo(),
                campaign.getCc(),
                campaign.getBcc(),
                campaign.getTitle(),
                campaign.getContent(),
                mail.getViewCount(),
                mail.getCreatedAt()
        );
    }
}
