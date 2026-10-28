package com.crm.back.core.team.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.core.team.dto.TeamRequest.UpdateName;
import com.crm.back.core.team.dto.TeamResponse.MyTeamResponse;
import com.crm.back.core.team.dto.TeamUsagePassResponse;
import com.crm.back.data.entity.team.Team;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.entity.team.TeamUsagePass;
import com.crm.back.data.repository.team.TeamMemberRepository;
import com.crm.back.data.repository.team.TeamUsagePassRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamMemberRepository teamMemberRepository;
    private final TeamUsagePassRepository teamUsagePassRepository;

    @Transactional(readOnly = true)
    public List<MyTeamResponse> getMyTeams(UUID memberId) {
        return teamMemberRepository.findByMemberId(memberId).stream()
                .map(teamMember -> MyTeamResponse.from(teamMember.getTeam()))
                .toList();
    }

    @Transactional
    public MyTeamResponse updateName(UUID teamId, UpdateName request, UUID memberId) {
        TeamMember teamMember = teamMemberRepository.findByTeamIdAndMemberId(teamId, memberId)
                .orElseThrow(() -> new ForbiddenException("해당 팀에 접근할 권한이 없습니다."));

        Team team = teamMember.getTeam();
        team.updateName(request.name());
        return MyTeamResponse.from(team);
    }
    @Transactional(readOnly = true)
    public TeamUsagePassResponse getPlan(UUID teamId, UUID memberId) {
        if (!teamMemberRepository.existsByTeamIdAndMemberId(teamId, memberId)) {
            throw new ForbiddenException("팀 접근 권한이 없습니다.");
        }

        TeamUsagePass usagePass = teamUsagePassRepository.findByTeamId(teamId)
                .orElseThrow(() -> new EntityNotFoundException("팀 이용권을 찾을 수 없습니다."));
        return TeamUsagePassResponse.from(usagePass);
    }
}
