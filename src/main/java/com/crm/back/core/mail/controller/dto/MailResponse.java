package com.crm.back.core.mail.controller.dto;

import com.crm.back.data.entity.mail.Mail;
import lombok.Builder;

import java.util.UUID;

public class MailResponse {
    @Builder
    public record MailTrackingIdResponse(
            UUID trackingId
    ) {
        public static MailTrackingIdResponse from(Mail mail) {
            return MailTrackingIdResponse.builder()
                    .trackingId(mail.getId())
                    .build();
        }
    }
}
