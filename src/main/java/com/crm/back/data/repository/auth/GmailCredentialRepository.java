package com.crm.back.data.repository.auth;

import com.crm.back.data.entity.auth.GmailCredential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GmailCredentialRepository extends JpaRepository<GmailCredential, UUID> {

    Optional<GmailCredential> findByMemberId(UUID memberId);

    void deleteByMemberId(UUID memberId);
}
