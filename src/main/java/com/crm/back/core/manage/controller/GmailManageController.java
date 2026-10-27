package com.crm.back.core.manage.controller;

import com.crm.back.config.plan.PlanChecker;
import java.util.UUID;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crm.back.core.manage.controller.dto.GmailManageSummaryResponse;
import com.crm.back.core.manage.controller.dto.GmailBulkPerformanceResponse;
import com.crm.back.core.manage.controller.dto.GmailPendingReplyResponse;
import com.crm.back.core.manage.service.GmailManageService;
import com.crm.back.secret.annotation.AuthMember;
import com.crm.back.secret.dto.AuthMemberData;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Gmail Manage API", description = "Gmail 발송 관리 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mail/google/manage")
public class GmailManageController {

    private final GmailManageService gmailManageService;

    @Operation(summary = "Gmail 발송 통계 조회")
    @GetMapping("/summary")
    public ResponseEntity<GmailManageSummaryResponse> getSummary(
            @AuthMember AuthMemberData member,
            @RequestParam("teamId") @PlanChecker UUID teamId,
            @RequestParam(name = "days", defaultValue = "28") int days
    ) {
        return ResponseEntity.ok(
                gmailManageService.getSummary(teamId, member.id(), days)
        );
    }

    @Operation(summary = "Gmail 일괄 발송 실적 순위 조회")
    @GetMapping("/bulk-performance")
    public ResponseEntity<List<GmailBulkPerformanceResponse>> getBulkPerformance(
            @AuthMember AuthMemberData member,
            @RequestParam("teamId") @PlanChecker UUID teamId,
            @RequestParam(name = "days", defaultValue = "28") int days
    ) {
        return ResponseEntity.ok(
                gmailManageService.getBulkPerformance(teamId, member.id(), days)
        );
    }

    @Operation(summary = "답장이 필요한 Gmail 최신 목록 조회")
    @GetMapping("/pending-replies")
    public ResponseEntity<List<GmailPendingReplyResponse>> getPendingReplies(
            @AuthMember AuthMemberData member,
            @RequestParam("teamId") @PlanChecker UUID teamId
    ) {
        return ResponseEntity.ok(
                gmailManageService.getPendingReplies(teamId, member.id())
        );
    }
}
