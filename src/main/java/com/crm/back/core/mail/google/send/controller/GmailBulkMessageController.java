package com.crm.back.core.mail.google.send.controller;

import com.crm.back.config.plan.PlanChecker;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crm.back.core.mail.google.send.controller.dto.GmailBulkMessageResponse.Detail;
import com.crm.back.core.mail.google.send.controller.dto.GmailBulkMessageResponse.ListItem;
import com.crm.back.core.mail.google.send.service.GmailBulkMessageService;
import com.crm.back.secret.annotation.AuthMember;
import com.crm.back.secret.dto.AuthMemberData;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Gmail Bulk Message API", description = "Gmail 일괄 발송 조회 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mail/google/bulk-messages")
public class GmailBulkMessageController {

    private final GmailBulkMessageService bulkMessageService;

    @Operation(summary = "Gmail 일괄 발송 목록 조회")
    @GetMapping
    public ResponseEntity<List<ListItem>> getBulkMessages(
            @AuthMember AuthMemberData member,
            @RequestParam("teamId") @PlanChecker UUID teamId
    ) {
        return ResponseEntity.ok(
                bulkMessageService.getBulkMessages(teamId, member.id())
        );
    }

    @Operation(summary = "Gmail 일괄 발송 세부 이메일 조회")
    @ApiResponse(responseCode = "200", description = "일괄 발송 조회 성공")
    @ApiResponse(responseCode = "404", description = "일괄 발송을 찾을 수 없음")
    @GetMapping("/{bulkMessageId}/messages")
    public ResponseEntity<Detail> getBulkMessage(
            @AuthMember AuthMemberData member,
            @RequestParam("teamId") @PlanChecker UUID teamId,
            @PathVariable("bulkMessageId") UUID bulkMessageId
    ) {
        return ResponseEntity.ok(
                bulkMessageService.getBulkMessage(teamId, member.id(), bulkMessageId)
        );
    }
}
