package com.crm.back.core.mail.service;

import com.crm.back.core.mail.adapter.MailCommandAdapter;
import com.crm.back.core.mail.adapter.MailQueryAdapter;
import com.crm.back.data.entity.mail.ScheduledMail;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledMailJob {

    private final MailQueryAdapter mailQueryAdapter;
    private final MailCommandAdapter mailCommandAdapter;
    private final MailService mailService;

    @Scheduled(fixedDelayString = "${mail.schedule.poll-interval-ms:60000}")
    public void sendDueMails() {
        for (ScheduledMail scheduledMail : mailQueryAdapter.findDueScheduledMails()) {
            if (!mailCommandAdapter.claim(scheduledMail)) {
                continue;
            }

            try {
                mailService.sendScheduled(scheduledMail);
            } catch (Exception e) {
                log.warn("예약 메일 전송 실패 - scheduledMailId={}", scheduledMail.getId(), e);
                mailCommandAdapter.markFailed(scheduledMail, e.getMessage());
                continue;
            }

            mailCommandAdapter.delete(scheduledMail);
        }
    }
}
