package com.crm.back.data.repository.mail;

import com.crm.back.data.entity.mail.Mail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MailRepository extends JpaRepository<Mail, UUID> {
    Optional<Mail> findByIdAndMemberId(UUID id, UUID memberId);
}
