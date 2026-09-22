package com.crm.back.core.customer.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crm.back.core.customer.dto.CustomerAiResponse.CustomerAiSummaryResponse;
import com.crm.back.core.customer.service.CustomerAiService;
import com.crm.back.secret.annotation.AuthMember;
import com.crm.back.secret.dto.AuthMemberData;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Customer API", description = "고객/담당자 관리 API")
@RestController
@RequestMapping("/api/customers/ai")
@RequiredArgsConstructor
public class CustomerAiController {

    private final CustomerAiService customerAiService;

    @Operation(summary = "고객 AI 요약", description = "고객의 기존 요약 및 메모 내역을 종합하여 AI 고객 요약을 생성합니다.")
    @ApiResponse(responseCode = "200", description = "고객 요약 생성 성공")
    @ApiResponse(responseCode = "404", description = "고객을 찾을 수 없음")
    @GetMapping("/{id}")
    public ResponseEntity<CustomerAiSummaryResponse> getCustomerSummary(
            @AuthMember AuthMemberData member,
            @Parameter(description = "고객 ID", required = true) @PathVariable("id") UUID id,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") UUID teamId) {
        CustomerAiSummaryResponse result = customerAiService.getCustomerSummary(teamId, id, member);
        return ResponseEntity.ok(result);
    }
}
