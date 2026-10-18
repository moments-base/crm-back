package com.crm.back.core.mail.google.push.dto;

public record GmailMessageDetail(
        String messageId,
        String threadId,
        String from,
        String inReplyTo,
        String subject,
        String body,
        boolean html
) {
}
