package com.crm.back.core.team.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import com.crm.back.config.plan.PlanChecker;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crm.back.core.team.dto.TeamProductRequest.Create;
import com.crm.back.core.team.dto.TeamProductRequest.Update;
import com.crm.back.core.team.dto.TeamProductResponse;
import com.crm.back.core.team.service.TeamProductService;
import com.crm.back.secret.annotation.AuthMember;
import com.crm.back.secret.dto.AuthMemberData;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Team Product API", description = "팀 제품 관리 API")
@RestController
@RequestMapping("/api/team-products")
@RequiredArgsConstructor
public class TeamProductController {

    private final TeamProductService teamProductService;

    @Operation(summary = "팀 제품 등록")
    @ApiResponse(responseCode = "201", description = "등록 성공")
    @PostMapping
    public ResponseEntity<TeamProductResponse> create(
            @AuthMember AuthMemberData member,
            @Parameter(description = "소속 팀 ID", required = true)
            @RequestParam(name = "teamId") @PlanChecker UUID teamId,
            @Valid @RequestBody Create request
    ) {
        TeamProductResponse response = teamProductService.create(teamId, request, member);
        return ResponseEntity.created(
                URI.create("/api/team-products/" + response.id() + "?teamId=" + teamId)
        ).body(response);
    }

    @Operation(summary = "팀 제품 목록 조회")
    @GetMapping
    public ResponseEntity<List<TeamProductResponse>> getAll(
            @AuthMember AuthMemberData member,
            @Parameter(description = "소속 팀 ID", required = true)
            @RequestParam(name = "teamId") @PlanChecker UUID teamId
    ) {
        return ResponseEntity.ok(teamProductService.getAll(teamId, member));
    }

    @Operation(summary = "팀 제품 수정")
    @PutMapping("/{productId}")
    public ResponseEntity<TeamProductResponse> update(
            @AuthMember AuthMemberData member,
            @Parameter(description = "팀 제품 ID", required = true)
            @PathVariable("productId") UUID productId,
            @Parameter(description = "소속 팀 ID", required = true)
            @RequestParam(name = "teamId") @PlanChecker UUID teamId,
            @Valid @RequestBody Update request
    ) {
        return ResponseEntity.ok(teamProductService.update(teamId, productId, request, member));
    }

    @Operation(summary = "팀 제품 삭제")
    @ApiResponse(responseCode = "204", description = "삭제 성공")
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> delete(
            @AuthMember AuthMemberData member,
            @Parameter(description = "팀 제품 ID", required = true)
            @PathVariable("productId") UUID productId,
            @Parameter(description = "소속 팀 ID", required = true)
            @RequestParam(name = "teamId") @PlanChecker UUID teamId
    ) {
        teamProductService.delete(teamId, productId, member);
        return ResponseEntity.noContent().build();
    }
}
