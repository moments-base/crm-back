package com.crm.back.core.mail.google.push.service.model;

public record GmailPushNotification(
        String emailAddress,
        String historyId
) {
    public void validate() {
        if(this.emailAddress == null || this.emailAddress.isBlank()) {
            throw new IllegalArgumentException("Gmail Push 알림 이메일 데이터가 올바르지 않습니다.");
        }

        if(this.historyId == null || this.historyId.isBlank()) {
            throw new IllegalArgumentException("Gmail Push 알림 history 데이터가 올바르지 않습니다.");
        }
    }
}
