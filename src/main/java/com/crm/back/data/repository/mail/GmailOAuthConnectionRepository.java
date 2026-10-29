package com.crm.back.data.repository.mail;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.crm.back.data.entity.mail.GmailOAuthConnection;

public interface GmailOAuthConnectionRepository extends JpaRepository<GmailOAuthConnection, UUID> {

    Optional<GmailOAuthConnection> findByTeamMemberId(UUID teamMemberId);
}
