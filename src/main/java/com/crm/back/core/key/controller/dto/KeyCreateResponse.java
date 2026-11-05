package com.crm.back.core.key.controller.dto;

import com.crm.back.data.entity.contact.MemberKey;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Schema(description = "문의 키 생성 응답")
public record KeyCreateResponse(
        UUID id,
        String name,

        @Schema(description = "이번 응답에서만 확인할 수 있는 원본 키")
        String key,

        LocalDateTime until,
        LocalDateTime createdAt
) {
    public static KeyCreateResponse from(MemberKey memberKey, String rawKey) {
        return KeyCreateResponse.builder()
                .id(memberKey.getId())
                .name(memberKey.getName())
                .key(rawKey)
                .until(memberKey.getUntil())
                .createdAt(memberKey.getCreatedAt())
                .build();
    }
}
