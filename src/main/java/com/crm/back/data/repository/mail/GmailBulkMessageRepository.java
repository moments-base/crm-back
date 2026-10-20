package com.crm.back.data.repository.mail;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.crm.back.data.entity.mail.GmailBulkMessage;

public interface GmailBulkMessageRepository extends JpaRepository<GmailBulkMessage, UUID> {

    List<GmailBulkMessage> findAllByTeamMemberIdOrderByCreatedAtDesc(UUID teamMemberId);

    Optional<GmailBulkMessage> findByIdAndTeamMemberId(
            UUID id,
            UUID teamMemberId
    );
}
