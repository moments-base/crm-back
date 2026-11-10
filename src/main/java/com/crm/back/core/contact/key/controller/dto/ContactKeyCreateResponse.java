package com.crm.back.core.contact.key.controller.dto;

import com.crm.back.data.entity.contact.ContactKey;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Schema(description = "문의 키 생성 응답")
public record ContactKeyCreateResponse(
        UUID id,
        String name,

        @Schema(description = "문의 등록 키")
        String key,
        LocalDateTime createdAt
) {
    public static ContactKeyCreateResponse from(ContactKey contactKey) {
        return ContactKeyCreateResponse.builder()
                .id(contactKey.getId())
                .name(contactKey.getName())
                .key(contactKey.getKey())
                .createdAt(contactKey.getCreatedAt())
                .build();
    }
}
