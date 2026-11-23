package com.crm.back.core.mail.controller;

import com.crm.back.core.mail.controller.dto.MailResponse;
import com.crm.back.core.mail.controller.dto.MailCampaignResponse;
import com.crm.back.core.mail.controller.dto.MailSendRequest;
import com.crm.back.core.mail.service.MailService;
import com.crm.back.secret.AuthMember;
import com.crm.back.secret.AuthMemberData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Base64;
import java.util.UUID;

@Tag(name = "Mail API", description = "Gmail 메일 전송 API")
@RestController
@RequestMapping("/api/mails")
@RequiredArgsConstructor
public class MailController {

    private static final byte[] TRACKING_PIXEL = Base64.getDecoder()
            .decode("R0lGODlhAQABAAD/ACwAAAAAAQABAAACADs=");

    private final MailService mailService;

    @Operation(summary = "내가 보낸 메일 조회")
    @GetMapping
    public ResponseEntity<List<MailResponse>> getSentMails(
            @AuthMember AuthMemberData member
    ) {
        return ResponseEntity.ok(mailService.getSentMails(member.id()));
    }

    @Operation(summary = "내 메일 캠페인별 발송 및 열람 통계 조회")
    @GetMapping("/campaigns")
    public ResponseEntity<List<MailCampaignResponse>> getCampaigns(
            @AuthMember AuthMemberData member
    ) {
        return ResponseEntity.ok(mailService.getCampaigns(member.id()));
    }

    @Operation(summary = "Gmail 메일 개별 전송")
    @PostMapping("/send")
    public ResponseEntity<Void> send(
            @AuthMember AuthMemberData member,
            @Valid @RequestBody MailSendRequest request
    ) {
        mailService.send(member.id(), request);
        if (request.scheduledAt() != null) {
            return ResponseEntity.accepted().build();
        }
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "메일 조회 추적 픽셀")
    @GetMapping("/view")
    public ResponseEntity<byte[]> view(@RequestParam UUID trackingId) {
        mailService.recordView(trackingId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-store, no-cache, must-revalidate")
                .contentType(MediaType.IMAGE_GIF)
                .body(TRACKING_PIXEL);
    }
}
