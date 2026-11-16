package com.crm.back.data.repository.mail;

import com.crm.back.data.entity.mail.ScheduledMail;
import com.crm.back.data.entity.mail.ScheduledMailStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ScheduledMailRepository extends JpaRepository<ScheduledMail, UUID> {

    @EntityGraph(attributePaths = "member")
    List<ScheduledMail> findTop100ByStatusAndScheduledAtLessThanEqualOrderByScheduledAtAsc(
            ScheduledMailStatus status,
            LocalDateTime scheduledAt
    );

    @Modifying
    @Query("""
            UPDATE ScheduledMail mail
            SET mail.status = :processing
            WHERE mail.id = :id
              AND mail.status = :pending
            """)
    int claim(
            @Param("id") UUID id,
            @Param("pending") ScheduledMailStatus pending,
            @Param("processing") ScheduledMailStatus processing
    );
}
