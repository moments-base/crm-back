package com.crm.back.core.mail.service;

import com.crm.back.config.plan.PlanChecker;
import com.crm.back.core.mail.adaper.MailCommandAdapter;
import com.crm.back.core.mail.adaper.MailQueryAdapter;
import com.crm.back.core.mail.controller.dto.MailRequest;
import com.crm.back.core.mail.controller.dto.MailResponse;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.mail.Mail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MailService {

    private final MailQueryAdapter mailQueryAdapter;
    private final MailCommandAdapter mailCommandAdapter;

    @Transactional
    public MailResponse.MailTrackingIdResponse createMail(@PlanChecker UUID memberId) {
        Member member = mailQueryAdapter.findMember(memberId);
        Mail mail = Mail.builder()
                .member(member)
                .build();
        Mail savedMail = mailCommandAdapter.saveMail(mail);
        return MailResponse.MailTrackingIdResponse.from(savedMail);
    }

    @Transactional
    public void sendMail(
            UUID trackingId,
            @PlanChecker UUID memberId,
            MailRequest.MailUpdateRequest dto
    ) {
        Mail mail = mailQueryAdapter.findMailByIdAndMemberId(trackingId, memberId);
        mail.update(dto.title(), dto.content());
        mail.resetCount();
    }

    @Transactional
    public void getTrackingImage(UUID trackingId) {
        Mail mail = mailQueryAdapter.findMail(trackingId);
        mail.addViewCount();
    }
}
