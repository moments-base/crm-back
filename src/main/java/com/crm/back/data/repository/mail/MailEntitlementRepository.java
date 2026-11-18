package com.crm.back.data.repository.mail;

import com.crm.back.data.entity.mail.MailEntitlement;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface MailEntitlementRepository extends JpaRepository<MailEntitlement, UUID> {

    Optional<MailEntitlement> findByMemberId(UUID memberId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select entitlement from MailEntitlement entitlement where entitlement.member.id = :memberId")
    Optional<MailEntitlement> findByMemberIdForUpdate(@Param("memberId") UUID memberId);
}
