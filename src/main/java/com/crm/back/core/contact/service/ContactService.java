package com.crm.back.core.contact.service;

import com.crm.back.core.contact.adapter.ContactCommandAdapter;
import com.crm.back.core.contact.controller.dto.ContactCreateRequest;
import com.crm.back.data.entity.contact.Contact;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactCommandAdapter contactCommandAdapter;

    @Transactional
    public void create(ContactCreateRequest dto) {
        Contact contact = Contact.builder()
                .name(dto.name().trim())
                .email(dto.email().trim())
                .type(dto.type().trim())
                .content(dto.content().trim())
                .build();

        contactCommandAdapter.saveContact(contact);
    }
}
