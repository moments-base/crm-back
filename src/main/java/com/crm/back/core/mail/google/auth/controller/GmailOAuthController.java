package com.crm.back.core.mail.google.auth.controller;

import com.crm.back.config.plan.PlanChecker;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crm.back.core.mail.google.auth.controller.dto.GmailOAuthCodeRequest;
import com.crm.back.core.mail.google.auth.controller.dto.GmailOAuthResponse;
import com.crm.back.core.mail.google.auth.service.GmailOAuthService;
import com.crm.back.secret.annotation.AuthMember;
import com.crm.back.secret.dto.AuthMemberData;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Gmail OAuth API", description = "Gmail 계정 연결과 연결 해제 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mail/google/oauth")
public class GmailOAuthController {

    private final GmailOAuthService gmailOAuthService;

    @Operation(summary = "Gmail OAuth 동의 화면 URL 생성")
    @GetMapping("/authorization-url")
    public ResponseEntity<GmailOAuthResponse.AuthorizationUrl> authorizationUrl(
            @AuthMember AuthMemberData member,
            @RequestParam("teamId") @PlanChecker UUID teamId
    ) {
        return ResponseEntity.ok(gmailOAuthService.createAuthorizationUrl(teamId, member.id()));
    }

    @Operation(summary = "프론트에서 받은 Google authorization code로 Gmail 연결")
    @PostMapping("/connect")
    public ResponseEntity<GmailOAuthResponse.Connection> connect(
            @AuthMember AuthMemberData member,
            @RequestParam("teamId") @PlanChecker UUID teamId,
            @Valid @RequestBody GmailOAuthCodeRequest request
    ) {
        return ResponseEntity.ok(gmailOAuthService.connect(
                teamId,
                member.id(),
                request.code(),
                request.state()
        ));
    }

    @Operation(summary = "현재 사용자의 Gmail 연결 상태 조회")
    @GetMapping("/connection")
    public ResponseEntity<GmailOAuthResponse.Connection> connection(
            @AuthMember AuthMemberData member,
            @RequestParam("teamId") @PlanChecker UUID teamId
    ) {
        return ResponseEntity.ok(gmailOAuthService.getConnection(teamId, member.id()));
    }

    @Operation(summary = "현재 사용자의 Gmail 연결 해제")
    @DeleteMapping("/connection")
    public ResponseEntity<Void> disconnect(
            @AuthMember AuthMemberData member,
            @RequestParam("teamId") @PlanChecker UUID teamId
    ) {
        gmailOAuthService.disconnect(teamId, member.id());
        return ResponseEntity.noContent().build();
    }
}
