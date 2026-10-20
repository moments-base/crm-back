package com.crm.back.data.repository.mail;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.crm.back.data.entity.mail.GmailOAuthState;

public interface GmailOAuthStateRepository extends JpaRepository<GmailOAuthState, UUID> {

    Optional<GmailOAuthState> findByStateHash(String stateHash);

    long deleteByExpiresAtBefore(LocalDateTime time);
}
