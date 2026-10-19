package com.crm.back.core.mail.google.push.service.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "gmailPushMessageFeignClient", url = "https://gmail.googleapis.com")
public interface GmailMessageFeignClient {

    @GetMapping("/gmail/v1/users/me/messages/{messageId}")
    MessageResponse getMessage(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @PathVariable("messageId") String messageId,
            @RequestParam("format") String format
    );

    @GetMapping("/gmail/v1/users/me/messages/{messageId}/attachments/{attachmentId}")
    AttachmentResponse getAttachment(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @PathVariable("messageId") String messageId,
            @PathVariable("attachmentId") String attachmentId
    );

    record MessageResponse(
            String id,
            String threadId,
            String internalDate,
            MessagePart payload
    ) {
    }

    record MessagePart(
            String mimeType,
            String filename,
            List<Header> headers,
            MessagePartBody body,
            List<MessagePart> parts
    ) {
    }

    record MessagePartBody(String data, String attachmentId) {
    }

    record AttachmentResponse(String data) {
    }

    record Header(String name, String value) {
    }
}
