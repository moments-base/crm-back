package com.crm.back.core.crm.controller;

import com.crm.back.core.crm.service.CrmBootstrapService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "1. CRM 초기 데이터", description = "전체 부트스트랩 데이터 조회 및 H2 DB 초기화")
@RestController
@RequestMapping("/api/crm")
@RequiredArgsConstructor
public class CrmController {

    private final CrmBootstrapService crmBootstrapService;

    @Operation(summary = "CRM 전체 부트스트랩 데이터 조회", description = "영업 단계, 딜, 조직, 활동, 계약 이력을 일괄 조회합니다.")
    @GetMapping("/bootstrap")
    public ResponseEntity<CrmBootstrapResponse> getBootstrapData() {
        return ResponseEntity.ok(crmBootstrapService.getBootstrapData());
    }

    @Operation(summary = "CRM 목 데이터 리셋", description = "초기 Mock 데이터셋으로 H2 DB를 리셋합니다.")
    @PostMapping("/reset")
    public ResponseEntity<CrmBootstrapResponse> resetData() {
        return ResponseEntity.ok(crmBootstrapService.resetData());
    }
}
