package com.crm.back.core.mail.google.auth.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.repository.team.TeamMemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GmailTeamMemberService {

    private final TeamMemberRepository teamMemberRepository;

    @Transactional(readOnly = true)
    public TeamMember getTeamMember(UUID teamId, UUID memberId) {
        return teamMemberRepository.findByTeamIdAndMemberId(teamId, memberId)
                .orElseThrow(() -> new ForbiddenException("해당 팀의 Gmail 계정에 접근할 권한이 없습니다."));
    }
}
