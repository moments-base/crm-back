package com.crm.back.core.mail.service;

import com.crm.back.core.mail.controller.dto.MailSendRequest;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@Component
public class GmailMimeMessageFactory {

    public String create(String recipient, MailSendRequest request) {
        validateHeaderValue(recipient);
        validateHeaderValue(request.subject());
        validateAddresses(request.cc());
        validateAddresses(request.bcc());

        StringBuilder message = new StringBuilder();
        appendHeader(message, "To", recipient);
        appendAddressHeader(message, "Cc", request.cc());
        appendAddressHeader(message, "Bcc", request.bcc());
        appendHeader(message, "Subject", encodeSubject(request.subject()));
        appendHeader(message, "MIME-Version", "1.0");
        appendHeader(message, "Content-Type", "text/html; charset=UTF-8");
        appendHeader(message, "Content-Transfer-Encoding", "base64");
        message.append("\r\n");
        message.append(Base64.getMimeEncoder(76, "\r\n".getBytes(StandardCharsets.US_ASCII))
                .encodeToString(request.bodyHtml().getBytes(StandardCharsets.UTF_8)));

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(message.toString().getBytes(StandardCharsets.UTF_8));
    }

    private void appendAddressHeader(StringBuilder message, String name, List<String> addresses) {
        if (addresses == null || addresses.isEmpty()) {
            return;
        }
        appendHeader(message, name, String.join(", ", addresses));
    }

    private void appendHeader(StringBuilder message, String name, String value) {
        message.append(name).append(": ").append(value).append("\r\n");
    }

    private String encodeSubject(String subject) {
        String encoded = Base64.getEncoder()
                .encodeToString(subject.getBytes(StandardCharsets.UTF_8));
        return "=?UTF-8?B?" + encoded + "?=";
    }

    private void validateAddresses(List<String> addresses) {
        if (addresses != null) {
            addresses.forEach(this::validateHeaderValue);
        }
    }

    private void validateHeaderValue(String value) {
        if (value.contains("\r") || value.contains("\n")) {
            throw new IllegalArgumentException("메일 헤더에는 줄바꿈 문자를 사용할 수 없습니다.");
        }
    }
}
