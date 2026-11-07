package com.crm.back.core.contact.key.controller.dto;

import com.crm.back.data.entity.contact.ContactKey;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Schema(description = "문의 키 조회 응답")
public record ContactKeyResponse(
        UUID id,
        String name,
        String key,
        LocalDateTime createdAt
) {
    public static ContactKeyResponse from(ContactKey contactKey) {
        return ContactKeyResponse.builder()
                .id(contactKey.getId())
                .name(contactKey.getName())
                .key(contactKey.getKey())
                .createdAt(contactKey.getCreatedAt())
                .build();
    }
}
