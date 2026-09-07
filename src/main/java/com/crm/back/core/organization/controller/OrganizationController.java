package com.crm.back.core.organization.controller;

import com.crm.back.core.organization.service.CustomerService;
import com.crm.back.data.entity.Organization;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "3. 고객 생애주기 (Organizations)", description = "고객사 목록 및 고객 생애주기 단계 이동 관리")
@RestController
@RequestMapping("/api/organizations")
@RequiredArgsConstructor
public class OrganizationController {

    private final CustomerService customerService;

    @Operation(summary = "전체 고객사/조직 목록 조회")
    @GetMapping
    public ResponseEntity<List<Organization>> getAllOrganizations() {
        return ResponseEntity.ok(customerService.getAllOrganizations());
    }

    @Operation(summary = "단일 조직 상세 조회")
    @GetMapping("/{id}")
    public ResponseEntity<Organization> getOrganizationById(@PathVariable String id) {
        return customerService.getOrganizationById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "고객 생애주기 단계 이동", description = "신규 고객(new) -> 이용 중(active) -> 반복 고객(repeat) -> 충성 고객(loyal) 단계로 이동하고 활동 이력을 기록합니다.")
    @PatchMapping("/{id}/stage")
    public ResponseEntity<Organization> updateCustomerStage(
            @PathVariable String id,
            @RequestBody UpdateCustomerStageRequest request
    ) {
        return ResponseEntity.ok(customerService.updateCustomerStage(id, request.getTargetCustomerStage()));
    }

    @Operation(summary = "조직 정보 수정")
    @PatchMapping("/{id}")
    public ResponseEntity<Organization> updateOrganization(
            @PathVariable String id,
            @RequestBody Organization updates
    ) {
        return ResponseEntity.ok(customerService.updateOrganization(id, updates));
    }
}
