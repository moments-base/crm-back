package com.crm.back.core.mail.google.push.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gmail.push")
public record GmailPushProperties(
        String topicName,
        String audience,
        String serviceAccountEmail
) {

    public boolean enabled() {
        return topicName != null && !topicName.isBlank();
    }

    public void validate() {
        if (!enabled()) {
            throw new IllegalStateException("Gmail Push 알림이 활성화되지 않았습니다.");
        }
        if (!topicName.startsWith("projects/") || !topicName.contains("/topics/")) {
            throw new IllegalStateException("GMAIL_PUSH_TOPIC_NAME 형식이 올바르지 않습니다.");
        }
        if (audience == null || audience.isBlank()) {
            throw new IllegalStateException("GMAIL_PUSH_AUDIENCE가 설정되지 않았습니다.");
        }
        if (serviceAccountEmail == null || serviceAccountEmail.isBlank()) {
            throw new IllegalStateException("GMAIL_PUSH_SERVICE_ACCOUNT_EMAIL이 설정되지 않았습니다.");
        }
    }
}
