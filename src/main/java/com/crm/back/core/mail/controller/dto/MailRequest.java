package com.crm.back.core.mail.controller.dto;

import jakarta.validation.constraints.Size;

public class MailRequest {
    public record MailUpdateRequest(
            @Size(max = 255) String title,
            String content
    ) {
    }

}
