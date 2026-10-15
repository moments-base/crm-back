package com.crm.back.data.repository.mail;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.crm.back.data.entity.mail.GmailMessage;

public interface GmailMessageRepository extends JpaRepository<GmailMessage, UUID> {

    Optional<GmailMessage> findByMessageIdAndMemberId(UUID messageId, UUID memberId);
}
