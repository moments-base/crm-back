package com.crm.back.core.mail.google.push.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.crm.back.core.mail.google.push.dto.GmailPubSubPushRequest;
import com.crm.back.core.mail.google.push.security.GmailPubSubTokenVerifier;
import com.crm.back.core.mail.google.push.service.GmailPushService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class GmailPushController {

    public static final String PUSH_PATH = "/api/mail/google/push";

    private final GmailPubSubTokenVerifier tokenVerifier;
    private final GmailPushService pushService;

    @PostMapping(PUSH_PATH)
    public ResponseEntity<Void> receive(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody GmailPubSubPushRequest request
    ) {
        tokenVerifier.verify(authorization);
        pushService.process(request);
        return ResponseEntity.noContent().build();
    }
}
