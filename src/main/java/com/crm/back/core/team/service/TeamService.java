package com.crm.back.core.team.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.core.team.dto.TeamResponse.MyTeamResponse;
import com.crm.back.data.repository.basic.TeamMemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamMemberRepository teamMemberRepository;

    @Transactional(readOnly = true)
    public List<MyTeamResponse> getMyTeams(UUID memberId) {
        return teamMemberRepository.findByMemberId(memberId).stream()
                .map(teamMember -> MyTeamResponse.from(teamMember.getTeam()))
                .toList();
    }
}
