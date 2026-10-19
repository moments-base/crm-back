package com.crm.back.data.repository.mail;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import com.crm.back.data.entity.mail.GmailMessage;

public interface GmailMessageRepository extends JpaRepository<GmailMessage, UUID> {

    @EntityGraph(attributePaths = "openedAt")
    List<GmailMessage> findAllByTeamMemberIdAndThreadRootIsNullAndDeletedFalseOrderByCreatedAtDesc(
            UUID teamMemberId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<GmailMessage> findByIdAndTeamMemberIdAndDeletedFalse(UUID id, UUID teamMemberId);

    Optional<GmailMessage> findByTeamMemberIdAndGmailMessageIdAndDeletedFalse(
            UUID teamMemberId,
            String gmailMessageId
    );

    List<GmailMessage> findAllByTeamMemberIdAndThreadIdAndDeletedFalse(
            UUID teamMemberId,
            String threadId
    );

    Optional<GmailMessage> findByTeamMemberIdAndThreadIdAndThreadRootIsNullAndDeletedFalse(
            UUID teamMemberId,
            String threadId
    );

    @Query("""
            select distinct message.threadRoot.id
            from GmailMessage message
            where message.teamMember.id = :teamMemberId
              and message.threadRoot is not null
              and message.direction = com.crm.back.data.entity.mail.GmailMessageDirection.INCOMING
              and message.deleted = false
            """)
    List<UUID> findThreadRootIdsWithIncomingReply(
            @Param("teamMemberId") UUID teamMemberId
    );
}
