package com.crm.back.data.entity.basic;

import com.crm.back.data.entity.contact.Contact;
import com.crm.back.data.entity.contact.ContactKey;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PlanType plan = PlanType.BASIC;

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Contact> contacts = new ArrayList<>();

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ContactKey> contactKeys = new ArrayList<>();

    public void updateProfile(String name, String picture) {
        this.name = name;
        this.picture = picture;
    }

}
