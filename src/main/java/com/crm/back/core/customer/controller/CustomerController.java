package com.crm.back.core.customer.controller;

import com.crm.back.config.plan.PlanChecker;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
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

import com.crm.back.core.customer.controller.dto.CustomerRequest.CustomerCreateRequest;
import com.crm.back.core.customer.controller.dto.CustomerRequest.CustomerFunnelUpdateRequest;
import com.crm.back.core.customer.controller.dto.CustomerRequest.CustomerUpdateRequest;
import com.crm.back.core.customer.controller.dto.CustomerResponse.CustomerDetailResponse;
import com.crm.back.core.customer.controller.dto.CustomerResponse.CustomerFunnelResponse;
import com.crm.back.core.customer.controller.dto.CustomerResponse.CustomerListResponse;
import com.crm.back.core.customer.service.CustomerService;
import com.crm.back.data.entity.customer.CustomerFunnelStatus;
import com.crm.back.secret.annotation.AuthMember;
import com.crm.back.secret.dto.AuthMemberData;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Customer API", description = "고객/담당자 관리 API")
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @Operation(summary = "고객 등록", description = "신규 고객(담당자)을 등록합니다.")
    @ApiResponse(responseCode = "201", description = "고객 등록 성공")
    @PostMapping
    public ResponseEntity<Void> createCustomer(
            @AuthMember AuthMemberData member,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") @PlanChecker UUID teamId,
            @Valid @RequestBody CustomerCreateRequest dto) {
        customerService.createCustomer(teamId, dto, member);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "고객 목록 조회", description = "전체 고객 목록 또는 특정 소속으로 필터링된 고객 목록을 조회합니다.")
    @GetMapping
    public ResponseEntity<List<CustomerListResponse>> getCustomers(
            @AuthMember AuthMemberData member,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") @PlanChecker UUID teamId,
            @RequestParam(name = "funnelStatus", required = false) CustomerFunnelStatus funnelStatus) {
        List<CustomerListResponse> result = customerService.getCustomers(
                teamId,
                funnelStatus,
                member
        );
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "고객 단건 조회", description = "ID로 고객 상세 정보를 조회합니다.")
    @ApiResponse(responseCode = "200", description = "고객 조회 성공")
    @ApiResponse(responseCode = "404", description = "고객을 찾을 수 없음")
    @GetMapping("/{id}")
    public ResponseEntity<CustomerDetailResponse> getCustomer(
            @AuthMember AuthMemberData member,
            @Parameter(description = "고객 ID", required = true) @PathVariable("id") UUID id,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") @PlanChecker UUID teamId) {
        CustomerDetailResponse result = customerService.getCustomer(teamId, id, member);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "고객 퍼널 단계 조회", description = "고객의 현재 퍼널 단계를 조회합니다.")
    @ApiResponse(responseCode = "200", description = "고객 퍼널 단계 조회 성공")
    @ApiResponse(responseCode = "404", description = "고객을 찾을 수 없음")
    @GetMapping("/{id}/funnel")
    public ResponseEntity<CustomerFunnelResponse> getCustomerFunnel(
            @AuthMember AuthMemberData member,
            @Parameter(description = "고객 ID", required = true) @PathVariable("id") UUID id,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") @PlanChecker UUID teamId) {
        CustomerFunnelResponse result = customerService.getCustomerFunnel(teamId, id, member);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "고객 정보 수정", description = "고객 정보(이름, 소속, 이메일, 전화번호, 요약)를 수정합니다.")
    @ApiResponse(responseCode = "200", description = "고객 수정 성공")
    @ApiResponse(responseCode = "404", description = "고객을 찾을 수 없음")
    @PutMapping("/{id}")
    public ResponseEntity<CustomerDetailResponse> updateCustomer(
            @AuthMember AuthMemberData member,
            @Parameter(description = "고객 ID", required = true) @PathVariable("id") UUID id,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") @PlanChecker UUID teamId,
            @Valid @RequestBody CustomerUpdateRequest dto) {
        CustomerDetailResponse result = customerService.updateCustomer(teamId, id, dto, member);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "고객 퍼널 단계 수정", description = "고객의 현재 퍼널 단계를 수정합니다.")
    @ApiResponse(responseCode = "200", description = "고객 퍼널 단계 수정 성공")
    @ApiResponse(responseCode = "404", description = "고객을 찾을 수 없음")
    @PutMapping("/{id}/funnel")
    public ResponseEntity<CustomerFunnelResponse> updateCustomerFunnel(
            @AuthMember AuthMemberData member,
            @Parameter(description = "고객 ID", required = true) @PathVariable("id") UUID id,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") @PlanChecker UUID teamId,
            @Valid @RequestBody CustomerFunnelUpdateRequest dto) {
        CustomerFunnelResponse result = customerService.updateCustomerFunnel(teamId, id, dto, member);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "고객 삭제", description = "고객을 삭제합니다.")
    @ApiResponse(responseCode = "204", description = "고객 삭제 성공")
    @ApiResponse(responseCode = "404", description = "고객을 찾을 수 없음")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(
            @AuthMember AuthMemberData member,
            @Parameter(description = "고객 ID", required = true) @PathVariable("id") UUID id,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") @PlanChecker UUID teamId) {
        customerService.deleteCustomer(teamId, id, member);
        return ResponseEntity.noContent().build();
    }
}
