package com.crm.back.secret.dto;

import java.util.UUID;

import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.basic.Role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "인증된 회원 정보 DTO")
public record AuthMemberData(
        @Schema(description = "회원 고유 식별자 (UUID)") UUID id,
        @Schema(description = "이메일 주소", example = "user@example.com") String email,
        @Schema(description = "회원 이름", example = "홍길동") String name,
        @Schema(description = "회원 권한", example = "ROLE_MEMBER") Role role
) {
    public static AuthMemberData from(Member member) {
        return AuthMemberData.builder()
                .id(member.getId())
                .email(member.getEmail())
                .name(member.getName())
                .role(member.getRole())
                .build();
    }
}
