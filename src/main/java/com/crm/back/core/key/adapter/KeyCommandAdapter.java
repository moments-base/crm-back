package com.crm.back.core.key.adapter;

import com.crm.back.config.annotation.CommandAdapter;
import com.crm.back.data.entity.contact.MemberKey;
import com.crm.back.data.repository.contact.MemberKeyRepository;
import lombok.RequiredArgsConstructor;

@CommandAdapter
@RequiredArgsConstructor
public class KeyCommandAdapter {

    private final MemberKeyRepository memberKeyRepository;

    public MemberKey save(MemberKey memberKey) {
        return memberKeyRepository.save(memberKey);
    }

    public void delete(MemberKey memberKey) {
        memberKeyRepository.delete(memberKey);
    }
}
