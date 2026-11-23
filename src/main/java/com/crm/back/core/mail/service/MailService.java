package com.crm.back.core.mail.service;

import com.crm.back.config.exception.MailSendException;
import com.crm.back.config.exception.MailSendLimitExceededException;
import com.crm.back.config.exception.OAuthException;
import com.crm.back.config.exception.PaymentRequiredException;
import com.crm.back.core.auth.adapter.GmailCommandAdapter;
import com.crm.back.core.auth.controller.dto.GoogleTokenResponse;
import com.crm.back.core.auth.service.client.GoogleOAuthClient;
import com.crm.back.core.mail.adapter.MailCommandAdapter;
import com.crm.back.core.mail.adapter.MailQueryAdapter;
import com.crm.back.core.mail.client.GmailClient;
import com.crm.back.core.mail.controller.dto.MailResponse;
import com.crm.back.core.mail.controller.dto.MailCampaignResponse;
import com.crm.back.core.mail.controller.dto.MailSendRequest;
import com.crm.back.data.entity.auth.GmailCredential;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.mail.MailCampaign;
import com.crm.back.data.entity.mail.MailEntitlement;
import com.crm.back.data.entity.mail.ScheduledMail;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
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

    @Value("${mail.url}")
    private String mailBaseUrl;

    @Transactional(readOnly = true)
    public List<MailResponse> getSentMails(UUID memberId) {
        return mailQueryAdapter.findSentMails(memberId).stream()
                .map(MailResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MailCampaignResponse> getCampaigns(UUID memberId) {
        return mailQueryAdapter.findCampaignStats(memberId).stream()
                .map(MailCampaignResponse::from)
                .toList();
    }

    @Transactional
    public void recordView(UUID trackingId) {
        mailQueryAdapter.findMailByTrackingId(trackingId).view();
    }

    @Transactional(noRollbackFor = {
            MailSendException.class, MailSendLimitExceededException.class, PaymentRequiredException.class
    })
    public void send(UUID memberId, MailSendRequest request) {
        if (request.scheduledAt() != null) {
            schedule(memberId, request);
            return;
        }

        sendNow(memberId, request);
    }

    @Transactional(noRollbackFor = {
            MailSendException.class, MailSendLimitExceededException.class, PaymentRequiredException.class
    })
    public void sendScheduled(ScheduledMail scheduledMail) {
        MailSendRequest request = new MailSendRequest(
                scheduledMail.getToRecipients(),
                scheduledMail.getCcRecipients(),
                scheduledMail.getBccRecipients(),
                scheduledMail.getSubject(),
                scheduledMail.getBodyHtml(),
                null,
                scheduledMail.isTrackingEnabled()
        );
        sendNow(scheduledMail.getMember().getId(), request);
    }

    private void schedule(UUID memberId, MailSendRequest request) {
        MailEntitlement entitlement = requireActiveEntitlement(mailQueryAdapter.findMailEntitlement(memberId));
        if (!entitlement.isActiveAt(request.scheduledAt())) {
            throw new PaymentRequiredException("예약 시각이 이메일 전송 이용권 기간을 벗어납니다.");
        }
        mailQueryAdapter.findGmailCredential(memberId);
        Member member = mailQueryAdapter.findMember(memberId);
        mailCommandAdapter.schedule(member, request);
    }

    private void sendNow(UUID memberId, MailSendRequest request) {
        MailEntitlement entitlement = requireActiveEntitlement(mailQueryAdapter.lockMailEntitlement(memberId));
        LocalDateTime today = LocalDateTime.now().toLocalDate().atStartOfDay();
        long sentToday = mailQueryAdapter.countSentMails(memberId, today, today.plusDays(1));
        if (sentToday + request.to().size() > entitlement.getDailySendLimit()) {
            throw new MailSendLimitExceededException(
                    "하루 메일 전송 한도 " + entitlement.getDailySendLimit() + "건을 초과했습니다."
            );
        }

        GmailCredential credential = getAvailableCredential(memberId);
        Member member = mailQueryAdapter.findMember(memberId);
        MailCampaign campaign = mailCommandAdapter.createCampaign(member, request);

        for (String recipient : request.to()) {
            requireActiveEntitlement(entitlement);
            UUID trackingId = request.isTrackingEnabled() ? UUID.randomUUID() : null;
            String trackingUrl = trackingId == null ? null : mailBaseUrl.replaceAll("/+$", "")
                    + "/api/mails/view?trackingId=" + trackingId;
            String rawMessage = mimeMessageFactory.create(recipient, request, trackingUrl);
            String messageId = gmailClient.send(credential.getAccessToken(), rawMessage);
            mailCommandAdapter.recordSentMail(campaign, messageId, recipient, trackingId);
        }
    }

    private MailEntitlement requireActiveEntitlement(MailEntitlement entitlement) {
        if (!entitlement.isActiveAt(LocalDateTime.now())) {
            throw new PaymentRequiredException("이메일 전송 이용권 기간이 아닙니다.");
        }
        return entitlement;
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
