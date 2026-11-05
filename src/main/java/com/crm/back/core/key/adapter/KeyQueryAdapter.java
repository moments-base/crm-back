package com.crm.back.core.key.adapter;

import com.crm.back.config.annotation.QueryAdapter;
import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.contact.MemberKey;
import com.crm.back.data.repository.basic.MemberRepository;
import com.crm.back.data.repository.contact.MemberKeyRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@QueryAdapter
@RequiredArgsConstructor
public class KeyQueryAdapter {

    private final MemberKeyRepository memberKeyRepository;
    private final MemberRepository memberRepository;

    public Member findMember(UUID memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다."));
    }

    public MemberKey findKey(UUID keyId, UUID memberId) {
        return memberKeyRepository.findByIdAndMemberId(keyId, memberId)
                .orElseThrow(() -> new EntityNotFoundException("문의 키를 찾을 수 없습니다."));
    }

    public List<MemberKey> findKeys(UUID memberId) {
        return memberKeyRepository.findAllByMemberIdOrderByCreatedAtDesc(memberId);
    }
}
