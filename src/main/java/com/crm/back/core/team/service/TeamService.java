package com.crm.back.core.team.service;

import java.util.List;

import com.crm.back.core.team.dto.TeamResponse.MyTeamResponse;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.repository.basic.TeamMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TeamService {

    private final TeamMemberRepository teamMemberRepository;

    public List<MyTeamResponse> getMyTeams(Member member) {
        return teamMemberRepository.findByMember(member).stream()
                .map(teamMember -> MyTeamResponse.from(teamMember.getTeam()))
                .toList();
    }
}
