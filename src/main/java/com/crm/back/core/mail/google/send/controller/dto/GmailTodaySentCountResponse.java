package com.crm.back.core.mail.google.send.controller.dto;

import lombok.Builder;

@Builder
public record GmailTodaySentCountResponse(long sentCount) {
}
