package com.crm.back.core.mail.controller;

import com.crm.back.core.mail.controller.dto.MailRequest;
import com.crm.back.core.mail.controller.dto.MailResponse;
import com.crm.back.core.mail.service.MailService;
import com.crm.back.secret.AuthMember;
import com.crm.back.secret.AuthMemberData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.UUID;

@Tag(name = "Mail API", description = "메일 추적 이미지 API")
@RestController
@RequestMapping("/api/mail")
@RequiredArgsConstructor
public class MailController {

    private static final byte[] TRACKING_PIXEL = Base64.getDecoder().decode(
            "R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7"
    );

    private final MailService mailService;

    @Operation(summary = "메일 추적 이미지 생성")
    @PostMapping("/images")
    public ResponseEntity<MailResponse.MailTrackingIdResponse> createTrackingImage(
            @AuthMember AuthMemberData member
    ) {
        var result = mailService.createMail(member.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @Operation(summary = "메일 전송")
    @PatchMapping("/{trackingId}")
    public ResponseEntity<Void> sendMail(
            @PathVariable("trackingId") UUID trackingId,
            @AuthMember AuthMemberData member,
            @Valid @RequestBody MailRequest.MailUpdateRequest dto
    ) {
        mailService.sendMail(trackingId, member.id(), dto);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "메일 추적 이미지 호출")
    @GetMapping(value = "/tracking-images/{trackingId}", produces = MediaType.IMAGE_GIF_VALUE)
    public ResponseEntity<byte[]> getTrackingImage(
            @PathVariable("trackingId") UUID trackingId
    ) {
        mailService.getTrackingImage(trackingId);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_GIF)
                .cacheControl(CacheControl.noStore())
                .body(TRACKING_PIXEL);
    }
}
