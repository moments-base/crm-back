package com.crm.back.core.auth.controller.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.basic.Role;
import com.crm.back.secret.dto.AuthMemberData;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "사용자 프로필 정보 응답 DTO")
public class UserResponse {

    @Schema(description = "사용자 고유 식별자 (UUID)")
    private UUID id;

    @Schema(description = "이메일 주소", example = "user@example.com")
    private String email;

    @Schema(description = "사용자 이름", example = "홍길동")
    private String name;

    @Schema(description = "프로필 이미지 URL")
    private String picture;

    @Schema(description = "소셜 로그인 제공자", example = "GOOGLE")
    private String provider;

    @Schema(description = "사용자 권한", example = "ROLE_MEMBER")
    private Role role;

    @Schema(description = "가입일시")
    private LocalDateTime createdAt;

    public static UserResponse from(Member member) {
        return UserResponse.builder()
                .id(member.getId())
                .email(member.getEmail())
                .name(member.getName())
                .picture(member.getPicture())
                .provider(member.getProvider())
                .role(member.getRole())
                .createdAt(member.getCreatedAt())
                .build();
    }

    public static UserResponse from(AuthMemberData authMember) {
        return UserResponse.builder()
                .id(authMember.id())
                .email(authMember.email())
                .name(authMember.name())
                .role(authMember.role())
                .build();
    }
}
