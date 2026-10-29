package com.crm.back.core.contact.service;

import com.crm.back.core.contact.controller.dto.ContactCreateRequest;
import com.crm.back.data.entity.contact.Contact;
import com.crm.back.data.repository.contact.ContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactRepository contactRepository;
    private final ContactRateLimiter contactRateLimiter;

    @Transactional
    public void create(ContactCreateRequest request, String clientAddress) {
        contactRateLimiter.check(clientAddress);
        Contact contact = Contact.builder()
                .name(request.name().trim())
                .email(request.email().trim())
                .type(request.type().trim())
                .content(request.content().trim())
                .build();

        contactRepository.save(contact);
    }
}
