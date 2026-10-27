package com.crm.back.data.repository.contact;

import com.crm.back.data.entity.contact.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ContactRepository extends JpaRepository<Contact, UUID> {
}
