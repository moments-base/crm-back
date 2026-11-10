package com.crm.back.core.contact.key.controller;

import com.crm.back.core.contact.key.controller.dto.ContactKeyCreateRequest;
import com.crm.back.core.contact.key.controller.dto.ContactKeyCreateResponse;
import com.crm.back.core.contact.key.controller.dto.ContactKeyResponse;
import com.crm.back.core.contact.key.service.ContactKeyService;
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

@Tag(name = "Contact Key API", description = "문의 키 관리 API")
@RestController
@RequestMapping("/api/contacts/keys")
@RequiredArgsConstructor
public class ContactKeyController {

    private final ContactKeyService contactKeyService;

    @Operation(summary = "문의 키 생성")
    @PostMapping
    public ResponseEntity<ContactKeyCreateResponse> createContactKey(
            @AuthMember AuthMemberData member,
            @Valid @RequestBody ContactKeyCreateRequest request
    ) {
        ContactKeyCreateResponse response = contactKeyService.createContactKey(member.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "문의 키 목록 조회")
    @GetMapping
    public ResponseEntity<List<ContactKeyResponse>> getContactKeys(
            @AuthMember AuthMemberData member
    ) {
        return ResponseEntity.ok(contactKeyService.getContactKeys(member.id()));
    }

    @Operation(summary = "문의 키 삭제")
    @DeleteMapping("/{contactKeyId}")
    public ResponseEntity<Void> deleteContactKey(
            @PathVariable UUID contactKeyId,
            @AuthMember AuthMemberData member
    ) {
        contactKeyService.deleteContactKey(contactKeyId, member.id());
        return ResponseEntity.noContent().build();
    }
}
