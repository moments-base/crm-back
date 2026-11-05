package com.crm.back.core.contact.adapter;

import com.crm.back.config.annotation.QueryAdapter;
import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.contact.Contact;
import com.crm.back.data.entity.contact.MemberKey;
import com.crm.back.data.repository.basic.MemberRepository;
import com.crm.back.data.repository.contact.MemberKeyRepository;
import com.crm.back.data.repository.contact.ContactRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@QueryAdapter
@RequiredArgsConstructor
public class ContactQueryAdapter {

    private final ContactRepository contactRepository;
    private final MemberRepository memberRepository;
    private final MemberKeyRepository memberKeyRepository;

    public Member findMember(UUID memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다."));
    }

    public Member findMemberByMemberKey(String rawKey) {
        MemberKey memberKey = memberKeyRepository.findByKeyHash(MemberKey.hash(rawKey))
                .orElseThrow(() -> new ForbiddenException("유효하지 않은 문의 키입니다."));

        if (memberKey.isExpired()) {
            throw new ForbiddenException("만료된 문의 키입니다.");
        }

        return memberKey.getMember();
    }

    public Contact findContact(UUID contactId, UUID memberId) {
        return contactRepository.findByIdAndMemberId(contactId, memberId)
                .orElseThrow(() -> new EntityNotFoundException("문의를 찾을 수 없습니다."));
    }

    public List<Contact> findContacts(UUID memberId) {
        return contactRepository.findAllByMemberIdOrderByCreatedAtDesc(memberId);
    }
}
