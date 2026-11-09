package com.crm.back.core.contact.contant.controller;

import com.crm.back.core.contact.contant.controller.dto.ContactCreateRequest;
import com.crm.back.core.contact.contant.controller.dto.ContactResponse;
import com.crm.back.core.contact.contant.controller.dto.ContactStatusUpdateRequest;
import com.crm.back.core.contact.contant.service.ContactService;
import com.crm.back.secret.AuthMember;
import com.crm.back.secret.AuthMemberData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Contact API", description = "문의 관리 API")
@RestController
@RequestMapping("/api/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    @Operation(summary = "문의 생성")
    @PostMapping
    public ResponseEntity<Void> createContact(
            @RequestParam String key,
            @Valid @RequestBody ContactCreateRequest request
    ) {
        contactService.createContact(key, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "문의 목록 조회")
    @GetMapping
    public ResponseEntity<List<ContactResponse>> getContacts(
            @AuthMember AuthMemberData member
    ) {
        return ResponseEntity.ok(contactService.getContacts(member.id()));
    }

    @Operation(summary = "문의 상세 조회")
    @GetMapping("/{contactId}")
    public ResponseEntity<ContactResponse> getContact(
            @PathVariable UUID contactId,
            @AuthMember AuthMemberData member
    ) {
        return ResponseEntity.ok(contactService.getContact(contactId, member.id()));
    }

    @Operation(summary = "문의 상태 변경")
    @PatchMapping("/{contactId}/status")
    public ResponseEntity<ContactResponse> updateContactStatus(
            @PathVariable UUID contactId,
            @AuthMember AuthMemberData member,
            @Valid @RequestBody ContactStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(contactService.updateContactStatus(contactId, member.id(), request));
    }
}
