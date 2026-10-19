package com.crm.back.core.mail.google.send.controller;

import java.util.Base64;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crm.back.core.mail.google.send.controller.dto.GmailConversationResponse;
import com.crm.back.core.mail.google.send.controller.dto.GmailMessageListResponse;
import com.crm.back.core.mail.google.send.controller.dto.GmailReplySendRequest;
import com.crm.back.core.mail.google.send.controller.dto.GmailReplySendResponse;
import com.crm.back.core.mail.google.send.controller.dto.GmailSendRequest;
import com.crm.back.core.mail.google.send.controller.dto.GmailSendResponse;
import com.crm.back.core.mail.google.send.service.GmailMessageService;
import com.crm.back.core.mail.google.send.service.GmailMessageRecordService;
import com.crm.back.core.mail.google.send.service.GmailReplyService;
import com.crm.back.secret.annotation.AuthMember;
import com.crm.back.secret.dto.AuthMemberData;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Gmail Message API", description = "연결된 Gmail 계정으로 메일을 발송하는 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mail/google/messages")
public class GmailMessageController {

    private static final byte[] TRANSPARENT_GIF = Base64.getDecoder()
            .decode("R0lGODlhAQABAAD/ACwAAAAAAQABAAACADs=");

    private final GmailMessageService gmailMessageService;
    private final GmailMessageRecordService gmailMessageRecordService;
    private final GmailReplyService gmailReplyService;

    @Operation(summary = "Gmail 메일 발송")
    @PostMapping("/send")
    public ResponseEntity<GmailSendResponse> send(
            @AuthMember AuthMemberData member,
            @Valid @RequestBody GmailSendRequest request
    ) {
        return ResponseEntity.ok(gmailMessageService.send(member.id(), request));
    }

    @Operation(summary = "보낸 Gmail 메일 목록 조회")
    @GetMapping
    public ResponseEntity<List<GmailMessageListResponse>> getSentMessages(
            @AuthMember AuthMemberData member
    ) {
        return ResponseEntity.ok(gmailMessageRecordService.getSentMessages(member.id()));
    }

    @Operation(summary = "Gmail 메일 대화 전체 조회")
    @GetMapping("/{messageId}/conversation")
    public ResponseEntity<GmailConversationResponse> getConversation(
            @AuthMember AuthMemberData member,
            @PathVariable("messageId") UUID messageId
    ) {
        return ResponseEntity.ok(gmailReplyService.getConversation(member.id(), messageId));
    }

    @Operation(summary = "Gmail 메일 스레드에 답장 발송")
    @PostMapping("/{messageId}/replies")
    public ResponseEntity<GmailReplySendResponse> sendReply(
            @AuthMember AuthMemberData member,
            @PathVariable("messageId") UUID messageId,
            @Valid @RequestBody GmailReplySendRequest request
    ) {
        return ResponseEntity.ok(gmailReplyService.sendReply(member.id(), messageId, request));
    }

    @Operation(hidden = true)
    @GetMapping("/read/{messageId}")
    public ResponseEntity<byte[]> readMail(@PathVariable("messageId") UUID messageId) {
        gmailMessageRecordService.markOpened(messageId);

        return ResponseEntity.ok()
            .contentType(MediaType.IMAGE_GIF)
            .contentLength(TRANSPARENT_GIF.length)
            .header(HttpHeaders.CACHE_CONTROL, "no-store, no-cache, must-revalidate, max-age=0")
            .header(HttpHeaders.PRAGMA, "no-cache")
            .body(TRANSPARENT_GIF);
    }

}
