package com.crm.back.core.mail.service;

import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.auth.adapter.GmailCommandAdapter;
import com.crm.back.core.auth.controller.dto.GoogleTokenResponse;
import com.crm.back.core.auth.service.client.GoogleOAuthClient;
import com.crm.back.core.mail.adapter.MailCommandAdapter;
import com.crm.back.core.mail.adapter.MailQueryAdapter;
import com.crm.back.core.mail.client.GmailClient;
import com.crm.back.core.mail.controller.dto.MailSendRequest;
import com.crm.back.data.entity.auth.GmailCredential;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.mail.ScheduledMail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MailService {

    private final MailQueryAdapter mailQueryAdapter;
    private final MailCommandAdapter mailCommandAdapter;
    private final GmailCommandAdapter gmailCommandAdapter;
    private final GoogleOAuthClient googleOAuthClient;
    private final GmailClient gmailClient;
    private final GmailMimeMessageFactory mimeMessageFactory;

    public void send(UUID memberId, MailSendRequest request) {
        if (request.scheduledAt() != null) {
            schedule(memberId, request);
            return;
        }

        sendNow(memberId, request);
    }

    public void sendScheduled(ScheduledMail scheduledMail) {
        MailSendRequest request = new MailSendRequest(
                scheduledMail.getToRecipients(),
                scheduledMail.getCcRecipients(),
                scheduledMail.getBccRecipients(),
                scheduledMail.getSubject(),
                scheduledMail.getBodyHtml(),
                null
        );
        sendNow(scheduledMail.getMember().getId(), request);
    }

    private void schedule(UUID memberId, MailSendRequest request) {
        mailQueryAdapter.findGmailCredential(memberId);
        Member member = mailQueryAdapter.findMember(memberId);
        mailCommandAdapter.schedule(member, request);
    }

    private void sendNow(UUID memberId, MailSendRequest request) {
        GmailCredential credential = getAvailableCredential(memberId);

        for (String recipient : request.to()) {
            String rawMessage = mimeMessageFactory.create(recipient, request);
            gmailClient.send(credential.getAccessToken(), rawMessage);
        }
    }

    private GmailCredential getAvailableCredential(UUID memberId) {
        GmailCredential credential = mailQueryAdapter.findGmailCredential(memberId);
        if (!credential.needsRefresh()) {
            return credential;
        }
        if (credential.getRefreshToken() == null || credential.getRefreshToken().isBlank()) {
            throw new OAuthException("Gmail 인증이 만료되었습니다. Gmail을 다시 연동해 주세요.");
        }

        GoogleTokenResponse tokenResponse = googleOAuthClient.refreshGoogleToken(
                credential.getRefreshToken()
        );
        return gmailCommandAdapter.updateAccessToken(credential, tokenResponse);
    }
}
