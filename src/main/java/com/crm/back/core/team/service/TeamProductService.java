package com.crm.back.core.team.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.core.team.dto.TeamProductRequest.Create;
import com.crm.back.core.team.dto.TeamProductRequest.Update;
import com.crm.back.core.team.dto.TeamProductResponse;
import com.crm.back.data.entity.team.Team;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.entity.team.TeamProduct;
import com.crm.back.data.repository.team.TeamMemberRepository;
import com.crm.back.data.repository.team.TeamProductRepository;
import com.crm.back.secret.dto.AuthMemberData;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TeamProductService {

    private final TeamProductRepository teamProductRepository;
    private final TeamMemberRepository teamMemberRepository;

    @Transactional
    public TeamProductResponse create(UUID teamId, Create request, AuthMemberData authMemberData) {
        Team team = validateTeamMembership(teamId, authMemberData.id());

        TeamProduct teamProduct = TeamProduct.builder()
                .summary(request.summary())
                .build();

        team.addTeamProduct(teamProduct);
        return TeamProductResponse.from(teamProductRepository.save(teamProduct));
    }

    @Transactional(readOnly = true)
    public List<TeamProductResponse> getAll(UUID teamId, AuthMemberData authMemberData) {
        Team team = validateTeamMembership(teamId, authMemberData.id());

        return team.getTeamProducts().stream()
                .map(TeamProductResponse::from)
                .toList();
    }

    @Transactional
    public TeamProductResponse update(
            UUID teamId,
            UUID productId,
            Update request,
            AuthMemberData authMemberData
    ) {
        TeamProduct teamProduct = findTeamProduct(teamId, productId, authMemberData);
        teamProduct.updateSummary(request.summary());
        return TeamProductResponse.from(teamProduct);
    }

    @Transactional
    public void delete(UUID teamId, UUID productId, AuthMemberData authMemberData) {
        TeamProduct teamProduct = findTeamProduct(teamId, productId, authMemberData);
        teamProductRepository.delete(teamProduct);
    }

    private TeamProduct findTeamProduct(
            UUID teamId,
            UUID productId,
            AuthMemberData authMemberData
    ) {
        validateTeamMembership(teamId, authMemberData.id());

        return teamProductRepository.findByIdAndTeamId(productId, teamId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "팀 제품을 찾을 수 없습니다. (ID: " + productId + ")"));
    }

    private Team validateTeamMembership(UUID teamId, UUID memberId) {
        TeamMember teamMember = teamMemberRepository.findByTeamIdAndMemberId(teamId, memberId)
                .orElseThrow(() -> new ForbiddenException("해당 팀에 대한 접근 권한이 없습니다."));
        return teamMember.getTeam();
    }
}
