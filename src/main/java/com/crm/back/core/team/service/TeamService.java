package com.crm.back.core.team.service;

import com.crm.back.core.team.adapter.TeamQueryAdapter;
import com.crm.back.core.team.controller.dto.TeamRequest.UpdateName;
import com.crm.back.core.team.controller.dto.TeamResponse;
import com.crm.back.core.team.controller.dto.TeamResponse.MyTeamResponse;
import com.crm.back.data.entity.team.Team;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.entity.team.TeamUsagePass;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamQueryAdapter teamQueryAdapter;

    @Transactional(readOnly = true)
    public List<MyTeamResponse> getMyTeams(UUID memberId) {
        List<TeamMember> teamMembers = teamQueryAdapter.findTeamMembers(memberId);
        return teamMembers.stream().map(MyTeamResponse::from).toList();
    }

    @Transactional
    public void updateName(UUID teamId, UpdateName request, UUID memberId) {
        TeamMember teamMember = teamQueryAdapter.findTeamMember(teamId, memberId);
        Team team = teamMember.getTeam();
        team.updateName(request.name());
    }

    @Transactional(readOnly = true)
    public TeamResponse.TeamUsagePassResponse getPlan(UUID teamId, UUID memberId) {
        TeamMember teamMember = teamQueryAdapter.findTeamMember(teamId, memberId);
        TeamUsagePass teamUsagePass = teamMember.getTeam().getUsagePass();
        return TeamResponse.TeamUsagePassResponse.from(teamUsagePass);
    }
}
