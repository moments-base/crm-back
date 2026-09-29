package com.crm.back.data.entity.customer;

import java.util.UUID;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import com.crm.back.data.entity.basic.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@SQLDelete(sql = "UPDATE customer_ai_summaries SET deleted = true WHERE id = ? AND deleted = false")
@SQLRestriction("deleted = false")
@Table(name = "customer_ai_summaries")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class CustomerAiSummary extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false, comment = "고객 AI 요약 고유 식별자")
    private UUID id;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, comment = "고객 식별자")
    private Customer customer;

    @Column(columnDefinition = "TEXT", comment = "고객 핵심 간단 요약")
    private String summary;

    @Column(nullable = false, columnDefinition = "TEXT", comment = "주요 니즈 및 논의된 내용")
    private String keyNeeds;

    @Column(nullable = false, columnDefinition = "TEXT", comment = "진행 상황")
    private String progress;

    @Column(nullable = false, columnDefinition = "TEXT", comment = "후속 조치 및 주의점")
    private String nextAction;

    public void updateContent(String summary, String keyNeeds, String progress, String nextAction) {
        this.summary = summary;
        this.keyNeeds = keyNeeds;
        this.progress = progress;
        this.nextAction = nextAction;
    }

}
