package com.crm.back.core.mail.adapter;

import com.crm.back.config.annotation.QueryAdapter;
import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.config.exception.OAuthException;
import com.crm.back.config.exception.PaymentRequiredException;
import com.crm.back.data.entity.auth.GmailCredential;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.mail.Mail;
import com.crm.back.data.entity.mail.MailEntitlement;
import com.crm.back.data.entity.mail.ScheduledMail;
import com.crm.back.data.entity.mail.ScheduledMailStatus;
import com.crm.back.data.repository.auth.GmailCredentialRepository;
import com.crm.back.data.repository.basic.MemberRepository;
import com.crm.back.data.repository.mail.MailEntitlementRepository;
import com.crm.back.data.repository.mail.MailCampaignRepository;
import com.crm.back.data.repository.mail.MailCampaignStats;
import com.crm.back.data.repository.mail.MailRepository;
import com.crm.back.data.repository.mail.ScheduledMailRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@QueryAdapter
@RequiredArgsConstructor
public class MailQueryAdapter {

    private final GmailCredentialRepository gmailCredentialRepository;
    private final MemberRepository memberRepository;
    private final ScheduledMailRepository scheduledMailRepository;
    private final MailRepository mailRepository;
    private final MailEntitlementRepository mailEntitlementRepository;
    private final MailCampaignRepository mailCampaignRepository;

    public GmailCredential findGmailCredential(UUID memberId) {
        return gmailCredentialRepository.findByMemberId(memberId)
                .orElseThrow(() -> new OAuthException("Gmail 연동이 필요합니다."));
    }

    public Member findMember(UUID memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다."));
    }

    public List<Mail> findSentMails(UUID memberId) {
        return mailRepository.findAllByCampaign_Member_IdOrderByCreatedAtDesc(memberId);
    }

    public List<MailCampaignStats> findCampaignStats(UUID memberId) {
        return mailCampaignRepository.findStatsByMemberId(memberId);
    }

    public Mail findMailByTrackingId(UUID trackingId) {
        return mailRepository.findByTrackingId(trackingId)
                .orElseThrow(() -> new EntityNotFoundException("메일을 찾을 수 없습니다."));
    }

    public MailEntitlement findMailEntitlement(UUID memberId) {
        return mailEntitlementRepository.findByMemberId(memberId)
                .orElseThrow(() -> new PaymentRequiredException("이메일 전송 이용권이 없습니다."));
    }

    public MailEntitlement lockMailEntitlement(UUID memberId) {
        return mailEntitlementRepository.findByMemberIdForUpdate(memberId)
                .orElseThrow(() -> new PaymentRequiredException("이메일 전송 이용권이 없습니다."));
    }

    public long countSentMails(UUID memberId, LocalDateTime start, LocalDateTime end) {
        return mailRepository.countByCampaign_Member_IdAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(
                memberId, start, end
        );
    }

    public List<ScheduledMail> findDueScheduledMails() {
        return scheduledMailRepository
                .findTop100ByStatusAndScheduledAtLessThanEqualOrderByScheduledAtAsc(
                        ScheduledMailStatus.PENDING,
                        LocalDateTime.now()
                );
    }
}
