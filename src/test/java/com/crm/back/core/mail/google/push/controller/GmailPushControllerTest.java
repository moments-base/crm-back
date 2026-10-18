package com.crm.back.core.mail.google.push.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.crm.back.core.mail.google.push.dto.GmailPubSubPushRequest;
import com.crm.back.core.mail.google.push.handler.GmailPushHandler;
import com.crm.back.core.mail.google.push.security.GmailPubSubTokenVerifier;

@ExtendWith(MockitoExtension.class)
class GmailPushControllerTest {

    @Mock
    private GmailPubSubTokenVerifier tokenVerifier;
    @Mock
    private GmailPushHandler pushHandler;

    @Test
    void verifiesRequestAndDelegatesToHandler() {
        GmailPushController controller = new GmailPushController(tokenVerifier, pushHandler);
        GmailPubSubPushRequest request = new GmailPubSubPushRequest(null, "subscription");

        assertEquals(204, controller.receive("Bearer token", request).getStatusCode().value());

        verify(tokenVerifier).verify("Bearer token");
        verify(pushHandler).handle(request);
    }
}
