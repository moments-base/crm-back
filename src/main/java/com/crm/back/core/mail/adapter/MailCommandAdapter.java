package com.crm.back.core.mail.adapter;

import com.crm.back.config.annotation.CommandAdapter;
import com.crm.back.core.mail.controller.dto.MailSendRequest;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.mail.Mail;
import com.crm.back.data.entity.mail.MailCampaign;
import com.crm.back.data.entity.mail.ScheduledMail;
import com.crm.back.data.entity.mail.ScheduledMailStatus;
import com.crm.back.data.repository.mail.MailCampaignRepository;
import com.crm.back.data.repository.mail.MailRepository;
import com.crm.back.data.repository.mail.ScheduledMailRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@CommandAdapter
@RequiredArgsConstructor
public class MailCommandAdapter {

    private final ScheduledMailRepository scheduledMailRepository;
    private final MailCampaignRepository mailCampaignRepository;
    private final MailRepository mailRepository;

    public MailCampaign createCampaign(Member member, MailSendRequest request) {
        MailCampaign campaign = MailCampaign.builder()
                .member(member)
                .title(request.subject())
                .content(request.bodyHtml())
                .cc(copyOrEmpty(request.cc()))
                .bcc(copyOrEmpty(request.bcc()))
                .build();
        return mailCampaignRepository.save(campaign);
    }

    public void recordSentMail(MailCampaign campaign, String messageId, String recipient, UUID trackingId) {
        Mail mail = Mail.builder()
                .id(messageId)
                .trackingId(trackingId)
                .campaign(campaign)
                .to(recipient)
                .build();
        mailRepository.save(mail);
    }

    public void schedule(Member member, MailSendRequest request) {
        ScheduledMail scheduledMail = ScheduledMail.builder()
                .member(member)
                .toRecipients(List.copyOf(request.to()))
                .ccRecipients(copyOrEmpty(request.cc()))
                .bccRecipients(copyOrEmpty(request.bcc()))
                .subject(request.subject())
                .bodyHtml(request.bodyHtml())
                .scheduledAt(request.scheduledAt())
                .trackingEnabled(request.isTrackingEnabled())
                .status(ScheduledMailStatus.PENDING)
                .build();
        scheduledMailRepository.save(scheduledMail);
    }

    public boolean claim(ScheduledMail scheduledMail) {
        int updated = scheduledMailRepository.claim(
                scheduledMail.getId(),
                ScheduledMailStatus.PENDING,
                ScheduledMailStatus.PROCESSING
        );
        if (updated == 1) {
            scheduledMail.markProcessing();
            return true;
        }
        return false;
    }

    public void delete(ScheduledMail scheduledMail) {
        scheduledMailRepository.deleteById(scheduledMail.getId());
    }

    public void markFailed(ScheduledMail scheduledMail, String failureMessage) {
        scheduledMail.markFailed(failureMessage);
        scheduledMailRepository.save(scheduledMail);
    }

    private List<String> copyOrEmpty(List<String> addresses) {
        return addresses == null ? List.of() : List.copyOf(addresses);
    }
}
