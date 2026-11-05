package com.crm.back.data.repository.contact;

import com.crm.back.data.entity.contact.MemberKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MemberKeyRepository extends JpaRepository<MemberKey, UUID> {

    List<MemberKey> findAllByMemberIdOrderByCreatedAtDesc(UUID memberId);

    Optional<MemberKey> findByIdAndMemberId(UUID id, UUID memberId);

    Optional<MemberKey> findByKeyHash(String keyHash);
}
