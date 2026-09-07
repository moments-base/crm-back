package com.crm.back.core.deal.controller;

import com.crm.back.core.deal.service.DealService;
import com.crm.back.data.entity.Deal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "2. 영업 파이프라인 (Deals)", description = "영업 딜 관리, 단계 전이 및 첫 구매 자동 승격")
@RestController
@RequestMapping("/api/deals")
@RequiredArgsConstructor
public class DealController {

    private final DealService dealService;

    @Operation(summary = "전체 딜 목록 조회")
    @GetMapping
    public ResponseEntity<List<Deal>> getAllDeals() {
        return ResponseEntity.ok(dealService.getAllDeals());
    }

    @Operation(summary = "단일 딜 상세 조회")
    @GetMapping("/{id}")
    public ResponseEntity<Deal> getDealById(@PathVariable String id) {
        return dealService.getDealById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "신규 딜 생성")
    @PostMapping
    public ResponseEntity<Deal> createDeal(@RequestBody CreateDealRequest request) {
        Deal created = dealService.createDeal(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "딜 정보 수정")
    @PatchMapping("/{id}")
    public ResponseEntity<Deal> updateDeal(@PathVariable String id, @RequestBody UpdateDealRequest request) {
        return ResponseEntity.ok(dealService.updateDeal(id, request));
    }

    @Operation(summary = "딜 단계 전환 (Transition)", description = "단계를 변경하고 체류시간과 이력을 기록합니다. '첫 구매(won)'로 변경 시 고객사 자동 승격 및 Purchase 계약이 생성됩니다.")
    @PostMapping("/{id}/transition")
    public ResponseEntity<Deal> transitionDeal(@PathVariable String id, @RequestBody DealTransitionRequest request) {
        return ResponseEntity.ok(dealService.transitionDeal(id, request));
    }
}
