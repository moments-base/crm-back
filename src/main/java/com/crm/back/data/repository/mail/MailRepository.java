package com.crm.back.data.repository.mail;

import com.crm.back.data.entity.mail.Mail;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MailRepository extends JpaRepository<Mail, String> {

    @EntityGraph(attributePaths = "campaign")
    List<Mail> findAllByCampaign_Member_IdOrderByCreatedAtDesc(UUID memberId);

    Optional<Mail> findByTrackingId(UUID trackingId);

    long countByCampaign_Member_IdAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(
            UUID memberId,
            LocalDateTime start,
            LocalDateTime end
    );
}
