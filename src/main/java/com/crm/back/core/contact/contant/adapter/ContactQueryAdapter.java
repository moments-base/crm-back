package com.crm.back.core.contact.contant.adapter;

import com.crm.back.config.annotation.QueryAdapter;
import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.config.exception.PaymentRequiredException;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.basic.MemberEntitlement;
import com.crm.back.data.entity.contact.Contact;
import com.crm.back.data.entity.contact.ContactKey;
import com.crm.back.data.repository.contact.ContactKeyRepository;
import com.crm.back.data.repository.contact.ContactRepository;
import com.crm.back.data.repository.basic.MemberEntitlementRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@QueryAdapter
@RequiredArgsConstructor
public class ContactQueryAdapter {

    private final ContactRepository contactRepository;
    private final ContactKeyRepository contactKeyRepository;
    private final MemberEntitlementRepository memberEntitlementRepository;

    public Member findMemberByContactKey(String key) {
        ContactKey contactKey = contactKeyRepository.findByKey(key)
                .orElseThrow(() -> new ForbiddenException("유효하지 않은 문의 키입니다."));

        return contactKey.getMember();
    }

    public Contact findContact(UUID contactId, UUID memberId) {
        return contactRepository.findByIdAndMemberId(contactId, memberId)
                .orElseThrow(() -> new EntityNotFoundException("문의를 찾을 수 없습니다."));
    }

    public List<Contact> findContacts(UUID memberId) {
        return contactRepository.findAllByMemberIdOrderByCreatedAtDesc(memberId);
    }

    public void validateContactLimit(UUID memberId) {
        MemberEntitlement entitlement = memberEntitlementRepository.findByMemberId(memberId)
                .orElseThrow(() -> new EntityNotFoundException("사용권 정보를 찾을 수 없습니다."));
        long contactCount = contactRepository.countByMemberId(memberId);

        if (contactCount > entitlement.getContactStorageLimit()) {
            throw new PaymentRequiredException("문의 저장 한도를 초과했습니다.");
        }
    }
}
