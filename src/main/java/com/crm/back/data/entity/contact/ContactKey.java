package com.crm.back.data.entity.contact;

import com.crm.back.data.entity.basic.BaseEntity;
import com.crm.back.data.entity.basic.Member;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.UUID;

@Entity
@Table(name = "contact_keys")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE contact_keys SET deleted = true WHERE id = ? AND deleted = false")
@SQLRestriction("deleted = false")
public class ContactKey extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false, comment = "문의 키 고유 식별자")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false, length = 100)
    private String name;

    @Builder.Default
    @Column(nullable = false, unique = true, updatable = false, length = 255)
    private String key = "momentsbase_contact_" + UUID.randomUUID();

}
