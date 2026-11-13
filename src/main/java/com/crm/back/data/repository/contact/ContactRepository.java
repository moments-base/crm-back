package com.crm.back.data.repository.contact;

import com.crm.back.data.entity.contact.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContactRepository extends JpaRepository<Contact, UUID> {

    List<Contact> findAllByMemberIdOrderByCreatedAtDesc(UUID memberId);

    Optional<Contact> findByIdAndMemberId(UUID id, UUID memberId);

    long countByMemberId(UUID memberId);
}
