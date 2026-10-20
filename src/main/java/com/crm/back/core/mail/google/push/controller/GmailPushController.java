package com.crm.back.core.mail.google.push.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crm.back.core.mail.google.push.controller.dto.GmailPubSubPushRequest;
import com.crm.back.core.mail.google.push.service.GmailPushService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mail/google/push")
public class GmailPushController {

    private final GmailPushService gmailPushService;

    @PostMapping
    public ResponseEntity<Void> receive(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody GmailPubSubPushRequest request
    ) {
        gmailPushService.receive(authorization, request.encodedData());
        return ResponseEntity.noContent().build();
    }
}
