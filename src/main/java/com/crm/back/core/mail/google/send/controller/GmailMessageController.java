package com.crm.back.core.mail.google.send.controller;

import com.crm.back.config.plan.PlanChecker;
import com.crm.back.core.mail.google.send.controller.dto.*;
import com.crm.back.core.mail.google.send.service.GmailMessageRecordService;
import com.crm.back.core.mail.google.send.service.GmailMessageService;
import com.crm.back.core.mail.google.send.service.GmailReplyService;
import com.crm.back.secret.annotation.AuthMember;
import com.crm.back.secret.dto.AuthMemberData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.List;
import java.util.UUID;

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
            @RequestParam("teamId") @PlanChecker UUID teamId,
            @Valid @RequestBody GmailSendRequest dto
    ) {
        var result = gmailMessageService.send(teamId, member.id(), dto);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "보낸 Gmail 메일 목록 조회")
    @GetMapping
    public ResponseEntity<List<GmailMessageListResponse>> getSentMessages(
            @AuthMember AuthMemberData member,
            @RequestParam("teamId") @PlanChecker UUID teamId,
            @RequestParam(name = "days", defaultValue = "28") int days
    ) {
        var result = gmailMessageRecordService.getSentMessages(
                teamId,
                member.id(),
                days
        );
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Gmail 메일 대화 전체 조회")
    @GetMapping("/{messageId}/conversation")
    public ResponseEntity<GmailConversationResponse> getConversation(
            @AuthMember AuthMemberData member,
            @RequestParam("teamId") @PlanChecker UUID teamId,
            @PathVariable("messageId") UUID messageId
    ) {
        var result = gmailReplyService.getConversation(
                teamId,
                member.id(),
                messageId
        );
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Gmail 메일 스레드에 답장 발송")
    @PostMapping("/{messageId}/replies")
    public ResponseEntity<List<GmailReplySendResponse>> sendReply(
            @AuthMember AuthMemberData member,
            @RequestParam("teamId") @PlanChecker UUID teamId,
            @PathVariable("messageId") UUID messageId,
            @Valid @RequestBody GmailReplySendRequest request
    ) {
        var result = gmailReplyService.sendReply(
                teamId,
                member.id(),
                messageId,
                request
        );
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "오늘 보낸 Gmail 개수 조회")
    @GetMapping("/today-sent-count")
    public ResponseEntity<GmailTodaySentCountResponse> getTodaySentCount(
            @AuthMember AuthMemberData member,
            @RequestParam("teamId") @PlanChecker UUID teamId
    ) {
        return ResponseEntity.ok(
                gmailMessageService.getTodaySentCount(teamId, member.id())
        );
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
