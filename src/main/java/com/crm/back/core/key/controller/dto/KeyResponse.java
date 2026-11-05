package com.crm.back.core.key.controller.dto;

import com.crm.back.data.entity.contact.MemberKey;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Schema(description = "문의 키 조회 응답")
public record KeyResponse(
        UUID id,
        String name,
        LocalDateTime until,
        boolean expired,
        LocalDateTime createdAt
) {
    public static KeyResponse from(MemberKey memberKey) {
        return KeyResponse.builder()
                .id(memberKey.getId())
                .name(memberKey.getName())
                .until(memberKey.getUntil())
                .expired(memberKey.isExpired())
                .createdAt(memberKey.getCreatedAt())
                .build();
    }
}
