package com.crm.back.core.contact.key.adapter;

import com.crm.back.config.annotation.QueryAdapter;
import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.contact.ContactKey;
import com.crm.back.data.repository.basic.MemberRepository;
import com.crm.back.data.repository.contact.ContactKeyRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@QueryAdapter
@RequiredArgsConstructor
public class ContactKeyQueryAdapter {

    private final ContactKeyRepository contactKeyRepository;
    private final MemberRepository memberRepository;

    public Member findMember(UUID memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다."));
    }

    public ContactKey findContactKey(UUID contactKeyId, UUID memberId) {
        return contactKeyRepository.findByIdAndMemberId(contactKeyId, memberId)
                .orElseThrow(() -> new EntityNotFoundException("문의 키를 찾을 수 없습니다."));
    }

    public List<ContactKey> findContactKeys(UUID memberId) {
        return contactKeyRepository.findAllByMemberIdOrderByCreatedAtDesc(memberId);
    }
}
