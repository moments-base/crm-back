package com.crm.back.core.mail.adaper;

import com.crm.back.config.annotation.QueryAdapter;
import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.mail.Mail;
import com.crm.back.data.repository.basic.MemberRepository;
import com.crm.back.data.repository.mail.MailRepository;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@QueryAdapter
@RequiredArgsConstructor
public class MailQueryAdapter {

    private final MemberRepository memberRepository;
    private final MailRepository mailRepository;

    public Member findMember(UUID memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new ForbiddenException("해당 유저를 찾을 수 없습니다."));
    }

    public Mail findMailByIdAndMemberId(UUID trackingId, UUID memberId) {
        return mailRepository.findByIdAndMemberId(trackingId, memberId)
                .orElseThrow(() -> new ForbiddenException("해당 메일을 찾을 수 없습니다."));
    }

    public Mail findMail(UUID trackingId) {
        return mailRepository.findById(trackingId)
                .orElseThrow(() -> new ForbiddenException("해당 메일을 찾을 수 없습니다."));
    }
}
