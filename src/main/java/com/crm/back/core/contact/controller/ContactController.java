package com.crm.back.core.contact.controller;

import com.crm.back.core.contact.controller.dto.ContactCreateRequest;
import com.crm.back.core.contact.controller.dto.ContactResponse;
import com.crm.back.core.contact.controller.dto.ContactUpdateRequest;
import com.crm.back.core.contact.service.ContactService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
            @RequestHeader("X-Contact-Key") String key,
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

    @Operation(summary = "문의 수정")
    @PutMapping("/{contactId}")
    public ResponseEntity<ContactResponse> updateContact(
            @PathVariable UUID contactId,
            @AuthMember AuthMemberData member,
            @Valid @RequestBody ContactUpdateRequest request
    ) {
        return ResponseEntity.ok(contactService.updateContact(contactId, member.id(), request));
    }

    @Operation(summary = "문의 삭제")
    @DeleteMapping("/{contactId}")
    public ResponseEntity<Void> deleteContact(
            @PathVariable UUID contactId,
            @AuthMember AuthMemberData member
    ) {
        contactService.deleteContact(contactId, member.id());
        return ResponseEntity.noContent().build();
    }
}
