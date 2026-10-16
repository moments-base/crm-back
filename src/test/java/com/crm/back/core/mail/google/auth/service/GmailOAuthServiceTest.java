package com.crm.back.core.mail.google.auth.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.mail.google.auth.client.GmailOAuthClient;
import com.crm.back.core.mail.google.auth.config.GmailOAuthProperties;
import com.crm.back.core.mail.google.auth.security.GmailTokenCipher;
import com.crm.back.core.mail.google.auth.service.GmailOAuthStateService.ConsumedState;
import com.crm.back.core.mail.google.push.service.GmailWatchService;
import com.crm.back.data.repository.basic.MemberRepository;
import com.crm.back.data.repository.mail.GmailOAuthConnectionRepository;
import com.crm.back.data.repository.mail.GmailOAuthStateRepository;

@ExtendWith(MockitoExtension.class)
class GmailOAuthServiceTest {

    @Mock
    private GmailOAuthProperties properties;
    @Mock
    private GmailOAuthClient googleClient;
    @Mock
    private GmailTokenCipher tokenCipher;
    @Mock
    private MemberRepository memberRepository;
    @Mock
    private GmailOAuthConnectionRepository connectionRepository;
    @Mock
    private GmailOAuthStateRepository stateRepository;
    @Mock
    private GmailOAuthStateService stateService;
    @Mock
    private GmailWatchService gmailWatchService;

    @InjectMocks
    private GmailOAuthService gmailOAuthService;

    @Test
    void rejectsCodeWhenStateBelongsToAnotherMember() {
        UUID authenticatedMemberId = UUID.randomUUID();
        UUID stateOwnerId = UUID.randomUUID();
        when(stateService.consume(anyString()))
                .thenReturn(new ConsumedState(stateOwnerId, LocalDateTime.now().plusMinutes(5)));

        assertThrows(
                OAuthException.class,
                () -> gmailOAuthService.connect(authenticatedMemberId, "google-code", "oauth-state")
        );
        verifyNoInteractions(googleClient);
    }
}
