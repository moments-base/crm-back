package com.crm.back.core.mail.google.send.mime;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.crm.back.core.mail.google.send.dto.GmailSendRequest;

class GmailMimeMessageFactoryTest {

    private final GmailMimeMessageFactory factory = new GmailMimeMessageFactory(
            new GmailReadReceiptRenderer()
    );

    @Test
    void createsBase64UrlEncodedMimeMessage() {
        GmailSendRequest request = new GmailSendRequest(
                List.of("receiver@example.com"),
                List.of(),
                List.of(),
                "테스트 제목",
                "메일 본문",
                false
        );

        String raw = factory.create("sender@gmail.com", request, null);
        String mime = new String(Base64.getUrlDecoder().decode(raw), StandardCharsets.UTF_8);

        assertTrue(mime.contains("From: sender@gmail.com\r\n"));
        assertTrue(mime.contains("To: receiver@example.com\r\n"));
        assertTrue(mime.contains("Subject: =?UTF-8?B?"));
        assertTrue(mime.contains("Content-Type: text/plain; charset=UTF-8"));
    }

    @Test
    void createsThreadedReplyHeaders() {
        String raw = factory.createReply(
                "sender@gmail.com",
                List.of("customer@example.com"),
                List.of("manager@example.com"),
                "Re: Subject",
                "Reply body",
                false,
                "<reply@example.com>",
                "<original@example.com> <reply@example.com>"
        );
        String mime = new String(Base64.getUrlDecoder().decode(raw), StandardCharsets.UTF_8);

        assertTrue(mime.contains("To: customer@example.com\r\n"));
        assertTrue(mime.contains("Cc: manager@example.com\r\n"));
        assertTrue(mime.contains("In-Reply-To: <reply@example.com>\r\n"));
        assertTrue(mime.contains("References: <original@example.com> <reply@example.com>\r\n"));
        assertTrue(mime.contains("Content-Type: text/plain; charset=UTF-8"));
    }

    @Test
    void addsReadReceiptPixelToHtmlMessage() {
        String readReceiptUrl = "https://api.momentbase.com/api/mail/google/messages/read/message-id";
        GmailSendRequest request = new GmailSendRequest(
                List.of("receiver@example.com"),
                List.of(),
                List.of(),
                "추적 테스트",
                "<html><body><p>메일 본문</p></body></html>",
                true
        );

        String raw = factory.create("sender@gmail.com", request, readReceiptUrl);
        String mime = new String(Base64.getUrlDecoder().decode(raw), StandardCharsets.UTF_8);
        String encodedBody = mime.substring(mime.indexOf("\r\n\r\n") + 4);
        String htmlBody = new String(Base64.getMimeDecoder().decode(encodedBody), StandardCharsets.UTF_8);

        assertTrue(htmlBody.contains("<img src=\"" + readReceiptUrl + "\""));
        assertTrue(htmlBody.indexOf("<img") < htmlBody.indexOf("</body>"));
    }

    @Test
    void addsHtmlAlternativeWithReadReceiptToPlainTextMessage() {
        String readReceiptUrl = "https://api.momentbase.com/api/mail/google/messages/read/message-id";
        GmailSendRequest request = new GmailSendRequest(
                List.of("receiver@example.com"),
                List.of(),
                List.of(),
                "추적 테스트",
                "첫째 줄\n둘째 줄",
                false
        );

        String raw = factory.create("sender@gmail.com", request, readReceiptUrl);
        String mime = new String(Base64.getUrlDecoder().decode(raw), StandardCharsets.UTF_8);

        assertTrue(mime.contains("Content-Type: multipart/alternative"));
        assertTrue(mime.contains("Content-Type: text/plain; charset=UTF-8"));
        assertTrue(mime.contains("Content-Type: text/html; charset=UTF-8"));

        int htmlPartStart = mime.indexOf("Content-Type: text/html; charset=UTF-8");
        int htmlBodyStart = mime.indexOf("\r\n\r\n", htmlPartStart) + 4;
        int htmlBodyEnd = mime.indexOf("\r\n--", htmlBodyStart);
        String encodedHtml = mime.substring(htmlBodyStart, htmlBodyEnd);
        String htmlBody = new String(Base64.getMimeDecoder().decode(encodedHtml), StandardCharsets.UTF_8);

        assertTrue(htmlBody.contains(readReceiptUrl));
        assertTrue(htmlBody.contains("첫째 줄<br>둘째 줄"));
    }
}
