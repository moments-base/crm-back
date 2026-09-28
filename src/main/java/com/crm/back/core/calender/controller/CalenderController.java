package com.crm.back.core.calender.controller;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crm.back.core.calender.dto.CalenderRequest.Create;
import com.crm.back.core.calender.dto.CalenderRequest.Update;
import com.crm.back.core.calender.dto.CalenderRequest.UpdateAiData;
import com.crm.back.core.calender.dto.CalenderResponse;
import com.crm.back.core.calender.service.CalenderService;
import com.crm.back.secret.annotation.AuthMember;
import com.crm.back.secret.dto.AuthMemberData;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Calender API", description = "캘린더 일정 관리 API")
@RestController
@RequestMapping("/api/calenders")
@RequiredArgsConstructor
public class CalenderController {

    private final CalenderService calenderService;

    @Operation(summary = "일정 등록")
    @ApiResponse(responseCode = "201", description = "등록 성공")
    @PostMapping
    public ResponseEntity<CalenderResponse> create(
            @AuthMember AuthMemberData member,
            @RequestParam(name = "teamId") UUID teamId,
            @Valid @RequestBody Create request
    ) {
        CalenderResponse response = calenderService.create(teamId, request, member);
        return ResponseEntity.created(URI.create("/api/calenders/" + response.id())).body(response);
    }

    @Operation(summary = "일정 목록 조회", description = "from과 to를 함께 전달하면 해당 기간과 겹치는 일정만 조회합니다.")
    @GetMapping
    public ResponseEntity<List<CalenderResponse>> getAll(
            @AuthMember AuthMemberData member,
            @RequestParam(name = "teamId") UUID teamId,
            @Parameter(description = "조회 시작 일시")
            @RequestParam(name = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @Parameter(description = "조회 종료 일시")
            @RequestParam(name = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        return ResponseEntity.ok(calenderService.getAll(teamId, from, to, member));
    }

    @Operation(summary = "일정 단건 조회")
    @GetMapping("/{calenderId}")
    public ResponseEntity<CalenderResponse> get(
            @AuthMember AuthMemberData member,
            @RequestParam(name = "teamId") UUID teamId,
            @PathVariable("calenderId") UUID calenderId
    ) {
        return ResponseEntity.ok(calenderService.get(teamId, calenderId, member));
    }

    @Operation(summary = "일정 수정")
    @PutMapping("/{calenderId}")
    public ResponseEntity<CalenderResponse> update(
            @AuthMember AuthMemberData member,
            @RequestParam(name = "teamId") UUID teamId,
            @PathVariable("calenderId") UUID calenderId,
            @Valid @RequestBody Update request
    ) {
        return ResponseEntity.ok(calenderService.update(teamId, calenderId, request, member));
    }

    @Operation(summary = "일정 AI 데이터 수정")
    @PatchMapping("/{calenderId}/ai-data")
    public ResponseEntity<CalenderResponse> updateAiData(
            @AuthMember AuthMemberData member,
            @RequestParam(name = "teamId") UUID teamId,
            @PathVariable("calenderId") UUID calenderId,
            @Valid @RequestBody UpdateAiData request
    ) {
        return ResponseEntity.ok(calenderService.updateAiData(teamId, calenderId, request, member));
    }

    @Operation(summary = "일정 활성화")
    @PatchMapping("/{calenderId}/activate")
    public ResponseEntity<CalenderResponse> activate(
            @AuthMember AuthMemberData member,
            @RequestParam(name = "teamId") UUID teamId,
            @PathVariable("calenderId") UUID calenderId
    ) {
        return ResponseEntity.ok(calenderService.activate(teamId, calenderId, member));
    }

    @Operation(summary = "일정 삭제")
    @ApiResponse(responseCode = "204", description = "삭제 성공")
    @DeleteMapping("/{calenderId}")
    public ResponseEntity<Void> delete(
            @AuthMember AuthMemberData member,
            @RequestParam(name = "teamId") UUID teamId,
            @PathVariable("calenderId") UUID calenderId
    ) {
        calenderService.delete(teamId, calenderId, member);
        return ResponseEntity.noContent().build();
    }
}
