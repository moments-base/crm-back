package com.crm.back.data.repository.contact;

import com.crm.back.data.entity.contact.ContactKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContactKeyRepository extends JpaRepository<ContactKey, UUID> {

    List<ContactKey> findAllByMemberIdOrderByCreatedAtDesc(UUID memberId);

    Optional<ContactKey> findByIdAndMemberId(UUID id, UUID memberId);

    Optional<ContactKey> findByKey(String key);
}
