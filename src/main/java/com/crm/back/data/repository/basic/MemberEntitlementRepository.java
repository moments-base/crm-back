package com.crm.back.data.repository.basic;

import com.crm.back.data.entity.basic.MemberEntitlement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MemberEntitlementRepository extends JpaRepository<MemberEntitlement, UUID> {

    Optional<MemberEntitlement> findByMemberId(UUID memberId);
}
