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

import com.crm.back.core.customer.controller.dto.CustomerMemoRequest.Create;
import com.crm.back.core.customer.controller.dto.CustomerMemoRequest.Update;
import com.crm.back.core.customer.controller.dto.CustomerMemoResponse;
import com.crm.back.core.customer.service.CustomerMemoService;
import com.crm.back.secret.annotation.AuthMember;
import com.crm.back.secret.dto.AuthMemberData;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Customer Memo API", description = "고객 메모 관리 API")
@RestController
@RequestMapping("/api/customers/{customerId}/memos")
@RequiredArgsConstructor
public class CustomerMemoController {

    private final CustomerMemoService customerMemoService;

    @Operation(summary = "고객 메모 목록 조회", description = "특정 고객의 메모를 최신 작성 순으로 조회합니다.")
    @GetMapping
    public ResponseEntity<List<CustomerMemoResponse>> getAll(
            @AuthMember AuthMemberData member,
            @Parameter(description = "고객 ID", required = true) @PathVariable("customerId") UUID customerId,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") @PlanChecker UUID teamId
    ) {
        return ResponseEntity.ok(customerMemoService.getAll(teamId, customerId, member));
    }

    @Operation(summary = "고객 메모 등록")
    @PostMapping
    public ResponseEntity<CustomerMemoResponse> create(
            @AuthMember AuthMemberData member,
            @Parameter(description = "고객 ID", required = true) @PathVariable("customerId") UUID customerId,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") @PlanChecker UUID teamId,
            @Valid @RequestBody Create request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerMemoService.create(teamId, customerId, request, member));
    }

    @Operation(summary = "고객 메모 수정")
    @PutMapping("/{memoId}")
    public ResponseEntity<CustomerMemoResponse> update(
            @AuthMember AuthMemberData member,
            @Parameter(description = "고객 ID", required = true) @PathVariable("customerId") UUID customerId,
            @Parameter(description = "메모 ID", required = true) @PathVariable("memoId") UUID memoId,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") @PlanChecker UUID teamId,
            @Valid @RequestBody Update request
    ) {
        return ResponseEntity.ok(customerMemoService.update(teamId, customerId, memoId, request, member));
    }

    @Operation(summary = "고객 메모 삭제")
    @DeleteMapping("/{memoId}")
    public ResponseEntity<Void> delete(
            @AuthMember AuthMemberData member,
            @Parameter(description = "고객 ID", required = true) @PathVariable("customerId") UUID customerId,
            @Parameter(description = "메모 ID", required = true) @PathVariable("memoId") UUID memoId,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") @PlanChecker UUID teamId
    ) {
        customerMemoService.delete(teamId, customerId, memoId, member);
        return ResponseEntity.noContent().build();
    }
}
