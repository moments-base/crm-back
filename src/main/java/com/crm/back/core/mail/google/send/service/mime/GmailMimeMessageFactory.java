package com.crm.back.core.mail.google.send.service.mime;

import com.crm.back.core.mail.google.send.controller.dto.GmailSendRequest;
import com.crm.back.core.mail.google.send.controller.dto.GmailSendRequest.GmailSendTo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GmailMimeMessageFactory {

    private final GmailReadReceiptRenderer readReceiptRenderer;

    public String create(String from, GmailSendRequest dto, GmailSendTo to, String readReceiptUrl) {
        validateHeaderValue(from, "From");

        StringBuilder message = new StringBuilder();

        String header = buildHeader(from, to, dto);
        message.append(header);
        String body = buildBody(readReceiptUrl, dto);
        message.append(body);

        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(message.toString().getBytes(StandardCharsets.UTF_8));
    }

    public String createReply(
            String from,
            String to,
            String subject,
            String body,
            boolean html,
            String inReplyTo,
            String references
    ) {
        validateHeaderValue(from, "From");
        validateHeaderValue(subject, "Subject");
        validateOptionalHeaderValue(inReplyTo, "In-Reply-To");
        validateOptionalHeaderValue(references, "References");

        GmailSendTo recipient = GmailSendTo.builder()
                .to(to)
                .build();
        GmailSendRequest request = GmailSendRequest.builder()
                .to(List.of(recipient))
                .cc(List.of())
                .bcc(List.of())
                .subject(subject)
                .body(body)
                .html(html)
                .build();
        StringBuilder message = new StringBuilder();
        message.append(buildHeader(from, recipient, request));
        appendOptionalHeader(message, "In-Reply-To", inReplyTo);
        appendOptionalHeader(message, "References", references);
        message.append(buildBody(null, request));

        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(message.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String buildHeader(String from, GmailSendTo to, GmailSendRequest request) {
        StringBuilder message = new StringBuilder();

        message.append("From: ").append(from).append("\r\n");
        message.append("To: ").append(to.to()).append("\r\n");

        appendRecipients(message, "Cc", request.cc());
        appendRecipients(message, "Bcc", request.bcc());

        message.append("Subject: ").append(encodedSubject(request.subject())).append("\r\n");
        message.append("MIME-Version: 1.0\r\n");

        return message.toString();
    }

    private void appendRecipients(StringBuilder message, String name, List<String> recipients) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }
        message.append(name).append(": ").append(String.join(", ", recipients)).append("\r\n");
    }

    private void appendOptionalHeader(StringBuilder message, String name, String value) {
        if (value != null && !value.isBlank()) {
            message.append(name).append(": ").append(value).append("\r\n");
        }
    }

    private String buildBody(String readReceiptUrl, GmailSendRequest request) {
        StringBuilder message = new StringBuilder();
        boolean readReceiptEnabled = readReceiptUrl != null && !readReceiptUrl.isBlank();

        if (readReceiptEnabled && !request.html()) {
            appendReadReceiptMultipartBody(message, request.body(), readReceiptUrl);

        } else if (request.html()) {
            String body = request.body();
            if (readReceiptEnabled) {
                body = readReceiptRenderer.appendToHtml(body, readReceiptUrl);
            }
            message.append("Content-Type: ").append("text/html").append("; charset=UTF-8\r\n");
            message.append("Content-Transfer-Encoding: base64\r\n\r\n");
            message.append(encodeMimeBody(body));

        } else {
            message.append("Content-Type: ").append("text/plain").append("; charset=UTF-8\r\n");
            message.append("Content-Transfer-Encoding: base64\r\n\r\n");
            message.append(encodeMimeBody(request.body()));

        }

        return message.toString();
    }

    private void appendReadReceiptMultipartBody(
            StringBuilder message,
            String plainText,
            String readReceiptUrl
    ) {
        String boundary = "----=_MomentBase_" + UUID.randomUUID();
        message.append("Content-Type: multipart/alternative; boundary=\"")
                .append(boundary)
                .append("\"\r\n\r\n");

        appendMimePart(message, boundary, "text/plain", plainText);
        appendMimePart(
                message,
                boundary,
                "text/html",
                readReceiptRenderer.plainTextToHtml(plainText, readReceiptUrl)
        );
        message.append("--").append(boundary).append("--\r\n");
    }

    private void appendMimePart(
            StringBuilder message,
            String boundary,
            String contentType,
            String body
    ) {
        message.append("--").append(boundary).append("\r\n");
        message.append("Content-Type: ").append(contentType).append("; charset=UTF-8\r\n");
        message.append("Content-Transfer-Encoding: base64\r\n\r\n");
        message.append(encodeMimeBody(body)).append("\r\n");
    }

    private String encodeMimeBody(String body) {
        return Base64.getMimeEncoder(76, "\r\n".getBytes(StandardCharsets.US_ASCII))
                .encodeToString(body.getBytes(StandardCharsets.UTF_8));
    }

    private String encodedSubject(String subject) {
        String encoded = Base64.getEncoder().encodeToString(subject.getBytes(StandardCharsets.UTF_8));
        return "=?UTF-8?B?" + encoded + "?=";
    }

    private void validateOptionalHeaderValue(String value, String name) {
        if (value != null) {
            validateHeaderValue(value, name);
        }
    }

    private void validateHeaderValue(String value, String name) {
        if (value == null || value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0) {
            throw new IllegalArgumentException(name + " 헤더에 허용되지 않는 값이 있습니다.");
        }
    }

}
