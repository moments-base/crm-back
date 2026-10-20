package com.crm.back.data.entity.customer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import com.crm.back.data.entity.basic.BaseEntity;
import com.crm.back.data.entity.team.Team;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@SQLDelete(sql = "UPDATE customers SET deleted = true WHERE id = ? AND deleted = false")
@SQLRestriction("deleted = false")
@Table(name = "customers")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Customer extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false, comment = "고객 고유 식별자")
    private UUID id;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false, comment = "소속 팀 식별자")
    private Team team;

    @Column(comment = "고객 이름")
    private String name;
    @Column(comment = "고객 소속")
    private String affiliation;
    @Column(comment = "이메일 주소")
    private String email;
    @Column(comment = "전화번호")
    private String phoneNumber;
    @Column(columnDefinition = "TEXT", comment = "고객 요약")
    private String summary;

    @Enumerated(EnumType.STRING)
    @Column(name = "funnel_status", nullable = false)
    @Builder.Default
    private CustomerFunnelStatus funnelStatus = CustomerFunnelStatus.POTENTIAL;

    public void updateSummary(String summary) {
        this.summary = summary;
    }

    public void promoteToPotential(String name) {
        if ((this.name == null || this.name.isBlank())
                && name != null
                && !name.isBlank()) {
            this.name = name.trim();
        }
        updateFunnelStatus(CustomerFunnelStatus.POTENTIAL);
    }

    public void updateFunnelStatus(CustomerFunnelStatus funnelStatus) {
        if (funnelStatus == null) {
            throw new IllegalArgumentException("Customer funnel status is required.");
        }
        this.funnelStatus = funnelStatus;
    }

    @Builder.Default
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt DESC")
    private List<CustomerMemo> memos = new ArrayList<>();

    public void addMemo(CustomerMemo memo) {
        if (memo == null) return;
        this.memos.add(memo);
        memo.setCustomer(this);
    }

    public void removeMemo(CustomerMemo memo) {
        if (memo == null) return;
        this.memos.remove(memo);
        memo.setCustomer(null);
    }

    @Builder.Default
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt DESC")
    private List<CustomerAiSummary> aiSummaries = new ArrayList<>();

    public void addAiSummary(CustomerAiSummary aiSummary) {
        if (aiSummary == null) return;
        this.aiSummaries.add(aiSummary);
        aiSummary.setCustomer(this);
    }

    public void update(
            String name,
            String affiliation,
            String email,
            String phoneNumber,
            String summary,
            CustomerFunnelStatus funnelStatus
    ) {
        this.name = name;
        this.affiliation = affiliation;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.summary = summary;
        if (funnelStatus != null) {
            this.funnelStatus = funnelStatus;
        }
    }
}
