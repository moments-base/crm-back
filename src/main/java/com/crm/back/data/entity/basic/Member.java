package com.crm.back.data.entity.basic;

import java.util.UUID;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@SQLDelete(sql = "UPDATE members SET deleted = true WHERE id = ? AND deleted = false")
@SQLRestriction("deleted = false")
@Table(name = "members")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Member extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false, comment = "회원 고유 식별자")
    private UUID id;

    @Column(nullable = false, unique = true, comment = "이메일 주소")
    private String email;

    @Column(nullable = false, comment = "회원 이름")
    private String name;

    @Column(comment = "프로필 이미지 URL")
    private String picture;

    @Column(nullable = false, comment = "OAuth 제공자 (예: GOOGLE)")
    private String provider;

    @Column(nullable = false, comment = "OAuth 제공자 고유 ID")
    private String providerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, comment = "회원 권한")
    @Builder.Default
    private Role role = Role.ROLE_MEMBER;

    public void updateProfile(String name, String picture) {
        if (name != null && !name.isBlank()) {
            this.name = name;
        }
        if (picture != null) {
            this.picture = picture;
        }
    }
}
