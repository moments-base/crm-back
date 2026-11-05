package com.crm.back.core.contact.service;

import com.crm.back.config.annotation.AiMemberId;
import com.crm.back.config.annotation.AiTool;
import com.crm.back.config.annotation.AiToolParam;
import com.crm.back.core.contact.adapter.ContactCommandAdapter;
import com.crm.back.core.contact.adapter.ContactQueryAdapter;
import com.crm.back.core.contact.controller.dto.ContactCreateRequest;
import com.crm.back.core.contact.controller.dto.ContactResponse;
import com.crm.back.core.contact.controller.dto.ContactUpdateRequest;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.contact.Contact;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContactService {

    private final ContactQueryAdapter contactQueryAdapter;
    private final ContactCommandAdapter contactCommandAdapter;

    @Transactional
    public void createContact(String key, ContactCreateRequest request) {
        Member member = contactQueryAdapter.findMemberByMemberKey(key);
        Contact contact = Contact.builder()
                .member(member)
                .source(request.source())
                .content(request.content())
                .externalId(request.externalId())
                .customer(request.customer())
                .metadata(request.metadata() != null ? request.metadata() : new LinkedHashMap<>())
                .rawData(request.rawData() != null ? request.rawData() : new LinkedHashMap<>())
                .build();

       contactCommandAdapter.save(contact);
    }

    @AiTool(
            name = "get_member_contacts",
            description = "회원에게 등록된 문의 목록을 최신순으로 조회합니다."
    )
    public List<ContactResponse> getContacts(
            @AiMemberId UUID memberId
    ) {
        return contactQueryAdapter.findContacts(memberId).stream()
                .map(ContactResponse::from)
                .toList();
    }

    @AiTool(
            name = "get_member_contact",
            description = "회원에게 등록된 특정 문의의 상세 정보를 조회합니다."
    )
    public ContactResponse getContact(
            @AiToolParam(description = "조회할 문의의 UUID") UUID contactId,
            @AiMemberId UUID memberId
    ) {
        return ContactResponse.from(contactQueryAdapter.findContact(contactId, memberId));
    }

    @Transactional
    public ContactResponse updateContact(UUID contactId, UUID memberId, ContactUpdateRequest request) {
        Contact contact = contactQueryAdapter.findContact(contactId, memberId);
        contact.update(
                request.source(),
                request.content(),
                request.externalId(),
                request.customer(),
                request.metadata(),
                request.rawData()
        );
        return ContactResponse.from(contact);
    }

    @Transactional
    public void deleteContact(UUID contactId, UUID memberId) {
        Contact contact = contactQueryAdapter.findContact(contactId, memberId);
        contactCommandAdapter.delete(contact);
    }
}
