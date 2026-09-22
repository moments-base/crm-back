package com.crm.back.core.sale.controller;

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

import com.crm.back.core.sale.dto.SaleRequest.Create;
import com.crm.back.core.sale.dto.SaleRequest.Update;
import com.crm.back.core.sale.dto.SaleResponse;
import com.crm.back.core.sale.service.SaleService;
import com.crm.back.data.entity.sale.SaleStatus;
import com.crm.back.secret.annotation.AuthMember;
import com.crm.back.secret.dto.AuthMemberData;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Sale API", description = "영업 기회 관리 API")
@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;

    @Operation(summary = "영업 기회 등록")
    @ApiResponse(responseCode = "201", description = "등록 성공")
    @PostMapping
    public ResponseEntity<SaleResponse> create(
            @AuthMember AuthMemberData member,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") UUID teamId,
            @Valid @RequestBody Create request
    ) {
        SaleResponse response = saleService.create(teamId, request, member);
        return ResponseEntity.created(URI.create("/api/sales/" + response.id())).body(response);
    }

    @Operation(summary = "영업 기회 목록 조회", description = "status를 전달하면 해당 영업 단계만 조회합니다.")
    @GetMapping
    public ResponseEntity<List<SaleResponse>> getAll(
            @AuthMember AuthMemberData member,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") UUID teamId,
            @Parameter(description = "영업 상태") @RequestParam(name = "status", required = false) SaleStatus status
    ) {
        return ResponseEntity.ok(saleService.getAll(teamId, status, member));
    }

    @Operation(summary = "영업 기회 단건 조회")
    @GetMapping("/{saleId}")
    public ResponseEntity<SaleResponse> get(
            @AuthMember AuthMemberData member,
            @Parameter(description = "영업 기회 ID", required = true) @PathVariable("saleId") UUID saleId,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") UUID teamId
    ) {
        return ResponseEntity.ok(saleService.get(teamId, saleId, member));
    }

    @Operation(summary = "영업 기회 수정")
    @PutMapping("/{saleId}")
    public ResponseEntity<SaleResponse> update(
            @AuthMember AuthMemberData member,
            @Parameter(description = "영업 기회 ID", required = true) @PathVariable("saleId") UUID saleId,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") UUID teamId,
            @Valid @RequestBody Update request
    ) {
        return ResponseEntity.ok(saleService.update(teamId, saleId, request, member));
    }

    @Operation(summary = "영업 기회 삭제")
    @ApiResponse(responseCode = "204", description = "삭제 성공")
    @DeleteMapping("/{saleId}")
    public ResponseEntity<Void> delete(
            @AuthMember AuthMemberData member,
            @Parameter(description = "영업 기회 ID", required = true) @PathVariable("saleId") UUID saleId,
            @Parameter(description = "소속 팀 ID", required = true) @RequestParam(name = "teamId") UUID teamId
    ) {
        saleService.delete(teamId, saleId, member);
        return ResponseEntity.noContent().build();
    }
}
