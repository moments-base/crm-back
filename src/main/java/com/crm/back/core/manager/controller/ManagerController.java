package com.crm.back.core.manager.controller;

import com.crm.back.core.manager.controller.dto.ManagerUsageResponse;
import com.crm.back.core.manager.service.ManagerService;
import com.crm.back.secret.AuthMember;
import com.crm.back.secret.AuthMemberData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Manager API", description = "매니저 사용량 및 한도 API")
@RestController
@RequestMapping("/api/manager")
@RequiredArgsConstructor
public class ManagerController {

    private final ManagerService managerService;

    @Operation(summary = "사용량 및 한도 조회")
    @GetMapping("/usage")
    public ResponseEntity<ManagerUsageResponse> getUsage(
            @AuthMember AuthMemberData member
    ) {
        return ResponseEntity.ok(managerService.getUsage(member.id()));
    }
}
