package com.crm.back.core.mail.google.push.dto;

public record GmailPubSubPushRequest(Message message, String subscription) {

    public record Message(
            String data,
            String messageId,
            String publishTime
    ) {
    }
}
