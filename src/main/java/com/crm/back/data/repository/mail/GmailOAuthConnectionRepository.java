package com.crm.back.data.repository.mail;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.crm.back.data.entity.mail.GmailOAuthConnection;

public interface GmailOAuthConnectionRepository extends JpaRepository<GmailOAuthConnection, UUID> {

    Optional<GmailOAuthConnection> findByMemberId(UUID memberId);

    Optional<GmailOAuthConnection> findByGoogleEmailIgnoreCase(String googleEmail);

    @Query("""
            select connection.member.id
            from GmailOAuthConnection connection
            where connection.watchExpiresAt is null
               or connection.watchExpiresAt < :expiresBefore
            """)
    List<UUID> findMemberIdsRequiringWatchRenewal(
            @Param("expiresBefore") LocalDateTime expiresBefore
    );
}
