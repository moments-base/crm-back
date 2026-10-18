package com.crm.back.core.mail.google.push.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import lombok.Getter;

@Getter
@Component
public class GmailPushProperties {

    private final String topicName;
    private final String audience;
    private final String serviceAccountEmail;

    public GmailPushProperties(
            @Value("${gmail.push.topic-name:}") String topicName,
            @Value("${gmail.push.audience:}") String audience,
            @Value("${gmail.push.service-account-email:}") String serviceAccountEmail
    ) {
        this.topicName = topicName == null ? "" : topicName.trim();
        this.audience = audience == null ? "" : audience.trim();
        this.serviceAccountEmail = serviceAccountEmail == null ? "" : serviceAccountEmail.trim();
    }

    public boolean enabled() {
        return !topicName.isBlank();
    }

    public void validate() {
        if (!enabled()) {
            return;
        }
        if (!topicName.startsWith("projects/") || !topicName.contains("/topics/")) {
            throw new IllegalStateException("GMAIL_PUSH_TOPIC_NAME 형식이 올바르지 않습니다.");
        }
        if (audience.isBlank()) {
            throw new IllegalStateException("GMAIL_PUSH_AUDIENCE가 설정되지 않았습니다.");
        }
        if (serviceAccountEmail.isBlank()) {
            throw new IllegalStateException("GMAIL_PUSH_SERVICE_ACCOUNT_EMAIL이 설정되지 않았습니다.");
        }
    }
}
