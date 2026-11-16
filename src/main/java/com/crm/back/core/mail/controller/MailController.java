package com.crm.back.core.mail.controller;

import com.crm.back.core.mail.controller.dto.MailSendRequest;
import com.crm.back.core.mail.service.MailService;
import com.crm.back.secret.AuthMember;
import com.crm.back.secret.AuthMemberData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Mail API", description = "Gmail 메일 전송 API")
@RestController
@RequestMapping("/api/mails")
@RequiredArgsConstructor
public class MailController {

    private final MailService mailService;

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
}
