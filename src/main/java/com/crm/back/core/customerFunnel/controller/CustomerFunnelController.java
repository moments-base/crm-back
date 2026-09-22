package com.crm.back.core.customerFunnel.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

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

import com.crm.back.core.customerFunnel.dto.CustomerFunnelRequest.Create;
import com.crm.back.core.customerFunnel.dto.CustomerFunnelRequest.Update;
import com.crm.back.core.customerFunnel.dto.CustomerFunnelResponse;
import com.crm.back.core.customerFunnel.service.CustomerFunnelService;
import com.crm.back.data.entity.customerFunnel.CustomerFunnelStatus;
import com.crm.back.secret.annotation.AuthMember;
import com.crm.back.secret.dto.AuthMemberData;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Customer Funnel API", description = "고객 퍼널 관리 API")
@RestController
@RequestMapping("/api/customer-funnels")
@RequiredArgsConstructor
public class CustomerFunnelController {

    private final CustomerFunnelService customerFunnelService;

    @Operation(summary = "고객 퍼널 등록")
    @ApiResponse(responseCode = "201", description = "등록 성공")
    @PostMapping
    public ResponseEntity<CustomerFunnelResponse> create(
            @AuthMember AuthMemberData member,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") UUID teamId,
            @Valid @RequestBody Create request
    ) {
        CustomerFunnelResponse response = customerFunnelService.create(teamId, request, member);
        return ResponseEntity.created(URI.create("/api/customer-funnels/" + response.id())).body(response);
    }

    @Operation(summary = "고객 퍼널 목록 조회", description = "status를 전달하면 해당 퍼널 단계만 조회합니다.")
    @GetMapping
    public ResponseEntity<List<CustomerFunnelResponse>> getAll(
            @AuthMember AuthMemberData member,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") UUID teamId,
            @Parameter(description = "퍼널 상태") @RequestParam(name = "status", required = false) CustomerFunnelStatus status
    ) {
        return ResponseEntity.ok(customerFunnelService.getAll(teamId, status, member));
    }

    @Operation(summary = "고객 퍼널 단건 조회")
    @GetMapping("/{funnelId}")
    public ResponseEntity<CustomerFunnelResponse> get(
            @AuthMember AuthMemberData member,
            @Parameter(description = "퍼널 ID", required = true) @PathVariable("funnelId") UUID funnelId,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") UUID teamId
    ) {
        return ResponseEntity.ok(customerFunnelService.get(teamId, funnelId, member));
    }

    @Operation(summary = "고객 퍼널 수정")
    @PutMapping("/{funnelId}")
    public ResponseEntity<CustomerFunnelResponse> update(
            @AuthMember AuthMemberData member,
            @Parameter(description = "퍼널 ID", required = true) @PathVariable("funnelId") UUID funnelId,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") UUID teamId,
            @Valid @RequestBody Update request
    ) {
        return ResponseEntity.ok(customerFunnelService.update(teamId, funnelId, request, member));
    }

    @Operation(summary = "고객 퍼널 삭제")
    @ApiResponse(responseCode = "204", description = "삭제 성공")
    @DeleteMapping("/{funnelId}")
    public ResponseEntity<Void> delete(
            @AuthMember AuthMemberData member,
            @Parameter(description = "퍼널 ID", required = true) @PathVariable("funnelId") UUID funnelId,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") UUID teamId
    ) {
        customerFunnelService.delete(teamId, funnelId, member);
        return ResponseEntity.noContent().build();
    }
}
