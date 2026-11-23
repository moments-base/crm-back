package com.crm.back.core.mail.service;

import com.crm.back.core.mail.controller.dto.MailSendRequest;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@Component
public class GmailMimeMessageFactory {

    public String create(String recipient, MailSendRequest request, String trackingUrl) {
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
        String html = renderLineBreaks(request.bodyHtml());
        if (trackingUrl != null) {
            String pixel = "<img src=\"" + trackingUrl + "\" width=\"1\" height=\"1\" alt=\"\">";
            int bodyEnd = html.toLowerCase(java.util.Locale.ROOT).lastIndexOf("</body>");
            html = bodyEnd >= 0
                    ? html.substring(0, bodyEnd) + pixel + html.substring(bodyEnd)
                    : html + pixel;
        }
        message.append(Base64.getMimeEncoder(76, "\r\n".getBytes(StandardCharsets.US_ASCII))
                .encodeToString(html.getBytes(StandardCharsets.UTF_8)));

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

    private String renderLineBreaks(String html) {
        StringBuilder rendered = new StringBuilder(html.length());
        int position = 0;

        while (position < html.length()) {
            int tagStart = html.indexOf('<', position);
            if (tagStart < 0) {
                appendText(rendered, html.substring(position));
                break;
            }

            appendText(rendered, html.substring(position, tagStart));
            int tagEnd = findTagEnd(html, tagStart);
            if (tagEnd < 0) {
                appendText(rendered, html.substring(tagStart));
                break;
            }

            rendered.append(html, tagStart, tagEnd + 1);
            position = tagEnd + 1;
        }

        return rendered.toString();
    }

    private int findTagEnd(String html, int tagStart) {
        char quote = 0;
        for (int i = tagStart + 1; i < html.length(); i++) {
            char current = html.charAt(i);
            if (quote != 0) {
                if (current == quote) {
                    quote = 0;
                }
            } else if (current == '\'' || current == '"') {
                quote = current;
            } else if (current == '>') {
                return i;
            }
        }
        return -1;
    }

    private void appendText(StringBuilder rendered, String text) {
        if (text.isBlank()) {
            rendered.append(text);
            return;
        }
        rendered.append(text.replace("\r\n", "\n")
                .replace('\r', '\n')
                .replace("\n", "<br>"));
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
