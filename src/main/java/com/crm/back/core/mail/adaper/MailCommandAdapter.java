package com.crm.back.core.mail.adaper;

import com.crm.back.config.annotation.CommandAdapter;
import com.crm.back.data.entity.mail.Mail;
import com.crm.back.data.repository.mail.MailRepository;
import lombok.RequiredArgsConstructor;

@CommandAdapter
@RequiredArgsConstructor
public class MailCommandAdapter {

    private final MailRepository mailRepository;

    public Mail saveMail(Mail mail) {
        return mailRepository.save(mail);
    }
}
