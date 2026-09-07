package com.crm.back.core.activity.controller;

import com.crm.back.core.activity.service.ActivityService;
import com.crm.back.data.entity.Activity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "4. 고객 접촉 활동 (Activities)", description = "미팅, 통화, 이메일, 노트 등 고객 상호작용 기록")
@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;

    @Operation(summary = "전체 활동 타임라인 조회", description = "organizationId 파라미터를 제공하면 해당 고객사의 활동만 필터링하여 조회합니다.")
    @GetMapping
    public ResponseEntity<List<Activity>> getAllActivities(@RequestParam(required = false) String organizationId) {
        if (organizationId != null && !organizationId.isBlank()) {
            return ResponseEntity.ok(activityService.getActivitiesByOrganization(organizationId));
        }
        return ResponseEntity.ok(activityService.getAllActivities());
    }

    @Operation(summary = "신규 활동 기록 등록", description = "활동을 저장하고 대상 조직의 최근 접촉 일자를 자동 갱신합니다.")
    @PostMapping
    public ResponseEntity<Activity> createActivity(@RequestBody CreateActivityRequest request) {
        Activity created = activityService.createActivity(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
