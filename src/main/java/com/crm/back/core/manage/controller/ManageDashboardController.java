package com.crm.back.core.manage.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crm.back.core.manage.controller.dto.ManageHomeResponse;
import com.crm.back.core.manage.controller.dto.ManageWeeklyPerformanceResponse;
import com.crm.back.core.manage.service.ManageDashboardService;
import com.crm.back.secret.annotation.AuthMember;
import com.crm.back.secret.dto.AuthMemberData;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Manage Dashboard API", description = "홈 업무 및 성과 분석 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/manage")
public class ManageDashboardController {

    private final ManageDashboardService manageDashboardService;

    @Operation(summary = "홈 오늘 할 일 조회")
    @GetMapping("/home")
    public ResponseEntity<ManageHomeResponse> getHome(
            @AuthMember AuthMemberData member,
            @RequestParam("teamId") UUID teamId
    ) {
        return ResponseEntity.ok(manageDashboardService.getHome(teamId, member.id()));
    }

    @Operation(summary = "주간 이메일 성과 조회")
    @GetMapping("/weekly-performance")
    public ResponseEntity<ManageWeeklyPerformanceResponse> getWeeklyPerformance(
            @AuthMember AuthMemberData member,
            @RequestParam("teamId") UUID teamId,
            @RequestParam(name = "weeks", defaultValue = "4") int weeks
    ) {
        return ResponseEntity.ok(
                manageDashboardService.getWeeklyPerformance(teamId, member.id(), weeks)
        );
    }
}
