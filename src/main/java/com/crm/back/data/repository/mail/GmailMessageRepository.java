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
import com.crm.back.data.entity.mail.GmailMessageDirection;

public interface GmailMessageRepository extends JpaRepository<GmailMessage, UUID> {

    interface GmailBulkPerformanceCount {
        UUID getBulkMessageId();
        String getTitle();
        String getDescription();
        Long getTotalSentCount();
        Long getOpenedCount();
        Long getRepliedCount();
    }

    @Query(value = """
            SELECT bulk.id AS "bulkMessageId",
                   bulk.title AS "title",
                   bulk.description AS "description",
                   COUNT(DISTINCT message.id) AS "totalSentCount",
                   COUNT(DISTINCT CASE
                       WHEN opened.message_id IS NOT NULL THEN message.id
                   END) AS "openedCount",
                   COUNT(DISTINCT CASE
                       WHEN reply.id IS NOT NULL THEN message.id
                   END) AS "repliedCount"
            FROM gmail_bulk_messages bulk
            JOIN gmail_messages message
              ON message.bulk_message_id = bulk.id
             AND message.thread_root_id IS NULL
             AND message.direction = 'OUTGOING'
             AND message.deleted = FALSE
            LEFT JOIN gmail_message_open_events opened
              ON opened.message_id = message.id
            LEFT JOIN gmail_messages reply
              ON reply.thread_root_id = message.id
             AND reply.direction = 'INCOMING'
             AND reply.deleted = FALSE
            WHERE bulk.team_member_id = :teamMemberId
              AND bulk.deleted = FALSE
            GROUP BY bulk.id, bulk.title, bulk.description
            """, nativeQuery = true)
    List<GmailBulkPerformanceCount> findBulkPerformanceCounts(
            @Param("teamMemberId") UUID teamMemberId
    );

    long countByTeamMemberIdAndThreadRootIsNullAndDirectionAndDeletedFalse(
            UUID teamMemberId,
            GmailMessageDirection direction
    );

    @Query("""
            select count(distinct message.id)
            from GmailMessage message
            join message.openedAt openedAt
            where message.teamMember.id = :teamMemberId
              and message.threadRoot is null
              and message.direction = com.crm.back.data.entity.mail.GmailMessageDirection.OUTGOING
              and message.deleted = false
            """)
    long countOpenedRootMessages(@Param("teamMemberId") UUID teamMemberId);

    @Query("""
            select count(distinct root.id)
            from GmailMessage message
            join message.threadRoot root
            where message.teamMember.id = :teamMemberId
              and message.direction = com.crm.back.data.entity.mail.GmailMessageDirection.INCOMING
              and message.deleted = false
              and root.direction = com.crm.back.data.entity.mail.GmailMessageDirection.OUTGOING
              and root.deleted = false
            """)
    long countRepliedRootMessages(@Param("teamMemberId") UUID teamMemberId);

    @EntityGraph(attributePaths = {"openedAt", "bulkMessage"})
    @Query("""
            select message
            from GmailMessage message
            where message.teamMember.id = :teamMemberId
              and message.threadRoot is null
              and message.direction = com.crm.back.data.entity.mail.GmailMessageDirection.OUTGOING
              and message.deleted = false
              and not exists (
                  select reply.id
                  from GmailMessage reply
                  where reply.threadRoot = message
                    and reply.direction = com.crm.back.data.entity.mail.GmailMessageDirection.INCOMING
                    and reply.deleted = false
              )
            order by coalesce(message.sentAt, message.createdAt) desc
            """)
    List<GmailMessage> findUnrepliedRootMessagesOrderByLatest(
            @Param("teamMemberId") UUID teamMemberId
    );

    @EntityGraph(attributePaths = "openedAt")
    List<GmailMessage> findAllByTeamMemberIdAndThreadRootIsNullAndDeletedFalseOrderByCreatedAtDesc(
            UUID teamMemberId
    );

    @EntityGraph(attributePaths = "openedAt")
    List<GmailMessage> findAllByBulkMessageIdAndTeamMemberIdAndThreadRootIsNullAndDeletedFalseOrderByCreatedAtAsc(
            UUID bulkMessageId,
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
