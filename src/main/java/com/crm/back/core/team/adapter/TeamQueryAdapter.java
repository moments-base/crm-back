package com.crm.back.core.team.adapter;

import com.crm.back.config.annotation.QueryAdapter;
import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.repository.team.TeamMemberRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@QueryAdapter
@RequiredArgsConstructor
public class TeamQueryAdapter {

    private final TeamMemberRepository teamMemberRepository;

    public List<TeamMember> findTeamMembers(UUID memberId) {
        return teamMemberRepository.findByMemberId(memberId);
    }

    public TeamMember findTeamMember(UUID teamId, UUID memberId) {
        return teamMemberRepository.findByTeamIdAndMemberId(teamId, memberId)
                .orElseThrow(() -> new ForbiddenException("해당 팀에 접근할 권한이 없습니다."));
    }

}
