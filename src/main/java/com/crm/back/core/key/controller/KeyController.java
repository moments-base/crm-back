package com.crm.back.core.key.controller;

import com.crm.back.core.key.controller.dto.KeyCreateRequest;
import com.crm.back.core.key.controller.dto.KeyCreateResponse;
import com.crm.back.core.key.controller.dto.KeyResponse;
import com.crm.back.core.key.service.KeyService;
import com.crm.back.secret.AuthMember;
import com.crm.back.secret.AuthMemberData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Tag(name = "Key API", description = "문의 키 관리 API")
@RestController
@RequestMapping("/api/keys")
@RequiredArgsConstructor
public class KeyController {

    private final KeyService keyService;

    @Operation(summary = "문의 키 생성", description = "생성된 원본 키는 이 응답에서만 반환됩니다.")
    @PostMapping
    public ResponseEntity<KeyCreateResponse> createKey(
            @AuthMember AuthMemberData member,
            @Valid @RequestBody KeyCreateRequest request
    ) {
        KeyCreateResponse response = keyService.createKey(member.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "문의 키 목록 조회", description = "보안을 위해 원본 키는 반환하지 않습니다.")
    @GetMapping
    public ResponseEntity<List<KeyResponse>> getKeys(
            @AuthMember AuthMemberData member
    ) {
        return ResponseEntity.ok(keyService.getKeys(member.id()));
    }

    @Operation(summary = "문의 키 상세 조회", description = "보안을 위해 원본 키는 반환하지 않습니다.")
    @GetMapping("/{keyId}")
    public ResponseEntity<KeyResponse> getKey(
            @PathVariable UUID keyId,
            @AuthMember AuthMemberData member
    ) {
        return ResponseEntity.ok(keyService.getKey(keyId, member.id()));
    }

    @Operation(summary = "문의 키 삭제")
    @DeleteMapping("/{keyId}")
    public ResponseEntity<Void> deleteKey(
            @PathVariable UUID keyId,
            @AuthMember AuthMemberData member
    ) {
        keyService.deleteKey(keyId, member.id());
        return ResponseEntity.noContent().build();
    }
}
