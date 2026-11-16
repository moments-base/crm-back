package com.crm.back.core.mail.adapter;

import com.crm.back.config.annotation.CommandAdapter;
import com.crm.back.core.mail.controller.dto.MailSendRequest;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.mail.ScheduledMail;
import com.crm.back.data.entity.mail.ScheduledMailStatus;
import com.crm.back.data.repository.mail.ScheduledMailRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@CommandAdapter
@RequiredArgsConstructor
public class MailCommandAdapter {

    private final ScheduledMailRepository scheduledMailRepository;

    public void schedule(Member member, MailSendRequest request) {
        ScheduledMail scheduledMail = ScheduledMail.builder()
                .member(member)
                .toRecipients(List.copyOf(request.to()))
                .ccRecipients(copyOrEmpty(request.cc()))
                .bccRecipients(copyOrEmpty(request.bcc()))
                .subject(request.subject())
                .bodyHtml(request.bodyHtml())
                .scheduledAt(request.scheduledAt())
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

    public void markSent(ScheduledMail scheduledMail) {
        scheduledMail.markSent();
        scheduledMailRepository.save(scheduledMail);
    }

    public void markFailed(ScheduledMail scheduledMail, String failureMessage) {
        scheduledMail.markFailed(failureMessage);
        scheduledMailRepository.save(scheduledMail);
    }

    private List<String> copyOrEmpty(List<String> addresses) {
        return addresses == null ? List.of() : List.copyOf(addresses);
    }
}
