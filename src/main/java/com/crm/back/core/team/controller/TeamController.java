package com.crm.back.core.team.controller;

import java.util.List;
import java.util.UUID;

import com.crm.back.config.plan.PlanChecker;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crm.back.core.team.dto.TeamRequest.UpdateName;
import com.crm.back.core.team.dto.TeamResponse.MyTeamResponse;
import com.crm.back.core.team.dto.TeamUsagePassResponse;
import com.crm.back.core.team.service.TeamService;
import com.crm.back.secret.annotation.AuthMember;
import com.crm.back.secret.dto.AuthMemberData;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Team API", description = "팀 관리 API")
@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;

    @Operation(summary = "내 소속 팀 목록 조회", description = "현재 로그인한 회원이 속한 팀 목록을 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiResponse(responseCode = "401", description = "로그인 필요")
    @GetMapping
    public ResponseEntity<List<MyTeamResponse>> getMyTeams(@AuthMember AuthMemberData member) {
        return ResponseEntity.ok(teamService.getMyTeams(member.id()));
    }

    @Operation(summary = "현재 팀 플랜 조회", description = "로그인한 사용자가 속한 팀의 플랜과 이용 가능 기간을 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiResponse(responseCode = "401", description = "로그인 필요")
    @ApiResponse(responseCode = "403", description = "팀 접근 권한 없음")
    @GetMapping("/{teamId}/plan")
    public ResponseEntity<TeamUsagePassResponse> getPlan(
            @AuthMember AuthMemberData member,
            @PathVariable("teamId") UUID teamId
    ) {
        return ResponseEntity.ok(teamService.getPlan(teamId, member.id()));
    }

    @Operation(summary = "팀명 수정", description = "현재 로그인한 회원이 속한 팀의 이름을 수정합니다.")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @ApiResponse(responseCode = "400", description = "유효하지 않은 팀명")
    @ApiResponse(responseCode = "401", description = "로그인 필요")
    @ApiResponse(responseCode = "403", description = "팀 접근 권한 없음")
    @PutMapping("/{teamId}")
    public ResponseEntity<MyTeamResponse> updateName(
            @AuthMember AuthMemberData member,
            @PathVariable("teamId") @PlanChecker UUID teamId,
            @Valid @RequestBody UpdateName request
    ) {
        return ResponseEntity.ok(teamService.updateName(teamId, request, member.id()));
    }
}
