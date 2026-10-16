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
    List<GmailMessage> findAllByMemberIdAndThreadRootIsNullAndDeletedFalseOrderByCreatedAtDesc(
            UUID memberId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<GmailMessage> findByMessageIdAndMemberIdAndDeletedFalse(UUID messageId, UUID memberId);

    Optional<GmailMessage> findByMemberIdAndGoogleMessageIdAndDeletedFalse(
            UUID memberId,
            String googleMessageId
    );

    List<GmailMessage> findAllByMemberIdAndThreadIdAndDeletedFalse(
            UUID memberId,
            String threadId
    );

    Optional<GmailMessage> findByMemberIdAndThreadIdAndThreadRootIsNullAndDeletedFalse(
            UUID memberId,
            String threadId
    );

    @Query("""
            select distinct message.threadRoot.messageId
            from GmailMessage message
            where message.memberId = :memberId
              and message.threadRoot is not null
              and message.direction = com.crm.back.data.entity.mail.GmailMessageDirection.INCOMING
              and message.deleted = false
            """)
    List<UUID> findThreadRootIdsWithIncomingReply(@Param("memberId") UUID memberId);
}
