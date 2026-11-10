package com.crm.back.core.contact.key.service;

import com.crm.back.core.contact.key.adapter.ContactKeyCommandAdapter;
import com.crm.back.core.contact.key.adapter.ContactKeyQueryAdapter;
import com.crm.back.core.contact.key.controller.dto.ContactKeyCreateRequest;
import com.crm.back.core.contact.key.controller.dto.ContactKeyCreateResponse;
import com.crm.back.core.contact.key.controller.dto.ContactKeyResponse;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.contact.ContactKey;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContactKeyService {

    private final ContactKeyQueryAdapter contactKeyQueryAdapter;
    private final ContactKeyCommandAdapter contactKeyCommandAdapter;

    @Transactional
    public ContactKeyCreateResponse createContactKey(UUID memberId, ContactKeyCreateRequest request) {
        Member member = contactKeyQueryAdapter.findMember(memberId);
        ContactKey contactKey = ContactKey.builder()
                .member(member)
                .name(request.name())
                .key("momentsbase_contact_" + UUID.randomUUID())
                .build();
        ContactKey savedContactKey = contactKeyCommandAdapter.save(contactKey);

        return ContactKeyCreateResponse.from(savedContactKey);
    }

    public List<ContactKeyResponse> getContactKeys(UUID memberId) {
        return contactKeyQueryAdapter.findContactKeys(memberId).stream()
                .map(ContactKeyResponse::from)
                .toList();
    }

    @Transactional
    public void deleteContactKey(UUID contactKeyId, UUID memberId) {
        ContactKey contactKey = contactKeyQueryAdapter.findContactKey(contactKeyId, memberId);
        contactKeyCommandAdapter.delete(contactKey);
    }
}
