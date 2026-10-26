package com.crm.back.data.entity.customer;

import com.crm.back.data.entity.basic.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.UUID;

@Deprecated(since = "26.10.27")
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
