package com.crm.back.data.entity.contact;

import com.crm.back.data.entity.basic.BaseEntity;
import com.crm.back.data.entity.basic.Member;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.type.SqlTypes;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "contacts")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@SQLDelete(sql = "UPDATE contacts SET deleted = true WHERE id = ? AND deleted = false")
@SQLRestriction("deleted = false")
public class Contact extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false, comment = "문의 고유 식별자")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false, length = 255, comment = "문의가 발생한 채널")
    private String source;

    @Column(nullable = false, columnDefinition = "TEXT", comment = "실제 문의 내용")
    private String content;

    @Column(name = "external_id", length = 255, comment = "외부 플랫폼에서 사용하는 문의 ID")
    private String externalId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, comment = "문의 처리 상태")
    @Builder.Default
    private ContactStatus status = ContactStatus.PENDING;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", comment = "문의한 고객의 식별 정보")
    private Map<String, Object> customer;

    @JdbcTypeCode(SqlTypes.JSON)
    @Builder.Default
    @Column(nullable = false, columnDefinition = "jsonb", comment = "문의별 추가 정보")
    private Map<String, Object> metadata = new LinkedHashMap<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Builder.Default
    @Column(
            name = "raw_data",
            nullable = false,
            columnDefinition = "jsonb",
            comment = "외부 플랫폼의 원본 데이터"
    )
    private Map<String, Object> rawData = new LinkedHashMap<>();

    public void update(
            String source,
            String content,
            String externalId,
            ContactStatus status,
            Map<String, Object> customer,
            Map<String, Object> metadata,
            Map<String, Object> rawData
    ) {
        this.source = source;
        this.content = content;
        this.externalId = externalId;
        this.status = status;
        this.customer = customer;
        this.metadata = metadata != null ? metadata : new LinkedHashMap<>();
        this.rawData = rawData != null ? rawData : new LinkedHashMap<>();
    }
}
