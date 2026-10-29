package com.crm.back.core.contact.controller;

import com.crm.back.core.contact.controller.dto.ContactCreateRequest;
import com.crm.back.core.contact.service.ContactService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;

@Tag(name = "Contact API", description = "문의 등록 API")
@RestController
@RequestMapping("/api/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    @Operation(summary = "문의 등록")
    @ApiResponse(responseCode = "201", description = "문의 등록 성공")
    @PostMapping
    public ResponseEntity<Void> create(
            @Valid @RequestBody ContactCreateRequest request,
            HttpServletRequest httpRequest
    ) {
        contactService.create(request, httpRequest.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
