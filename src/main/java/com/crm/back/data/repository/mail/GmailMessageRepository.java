package com.crm.back.data.repository.mail;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.crm.back.data.entity.mail.GmailMessage;

public interface GmailMessageRepository extends JpaRepository<GmailMessage, UUID> {

    @EntityGraph(attributePaths = "openedAt")
    List<GmailMessage> findAllByMemberIdAndDeletedFalseOrderByCreatedAtDesc(UUID memberId);

    Optional<GmailMessage> findByMessageIdAndMemberIdAndDeletedFalse(UUID messageId, UUID memberId);
}
