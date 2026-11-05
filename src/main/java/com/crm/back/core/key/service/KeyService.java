package com.crm.back.core.key.service;

import com.crm.back.core.key.adapter.KeyCommandAdapter;
import com.crm.back.core.key.adapter.KeyQueryAdapter;
import com.crm.back.core.key.controller.dto.KeyCreateRequest;
import com.crm.back.core.key.controller.dto.KeyCreateResponse;
import com.crm.back.core.key.controller.dto.KeyResponse;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.contact.MemberKey;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class KeyService {

    private final KeyQueryAdapter keyQueryAdapter;
    private final KeyCommandAdapter keyCommandAdapter;

    @Transactional
    public KeyCreateResponse createKey(UUID memberId, KeyCreateRequest request) {
        Member member = keyQueryAdapter.findMember(memberId);
        MemberKey.IssuedMemberKey issuedMemberKey = MemberKey.issue(
                member,
                request.name(),
                request.until()
        );
        MemberKey savedMemberKey = keyCommandAdapter.save(issuedMemberKey.memberKey());

        return KeyCreateResponse.from(savedMemberKey, issuedMemberKey.rawKey());
    }

    public List<KeyResponse> getKeys(UUID memberId) {
        return keyQueryAdapter.findKeys(memberId).stream()
                .map(KeyResponse::from)
                .toList();
    }

    public KeyResponse getKey(UUID keyId, UUID memberId) {
        return KeyResponse.from(keyQueryAdapter.findKey(keyId, memberId));
    }

    @Transactional
    public void deleteKey(UUID keyId, UUID memberId) {
        MemberKey memberKey = keyQueryAdapter.findKey(keyId, memberId);
        keyCommandAdapter.delete(memberKey);
    }
}
