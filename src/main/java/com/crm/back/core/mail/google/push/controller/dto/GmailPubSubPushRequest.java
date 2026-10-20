package com.crm.back.core.mail.google.push.controller.dto;

public record GmailPubSubPushRequest(Message message, String subscription) {

    public String encodedData() {
        return message == null ? null : message.data();
    }

    public record Message(
            String data,
            String messageId,
            String publishTime
    ) {
    }
}
