package com.crm.back.data.entity.customer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.crm.back.data.entity.basic.BaseEntity;
import com.crm.back.data.entity.basic.Team;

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

@Entity
@Table(name = "sales")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Sale extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false, comment = "영업 고유 식별자")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false, comment = "소속 팀 식별자")
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, comment = "고객 식별자")
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, comment = "영업 진행 단계")
    @Builder.Default
    private SaleStatus status = SaleStatus.LEAD;

    @Column(columnDefinition = "TEXT", comment = "영업 요약")
    private String summary;

    @Builder.Default
    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt DESC")
    private List<SaleMemo> memos = new ArrayList<>();

    public void update(String summary) {
        this.summary = summary;
    }

    public void changeStatus(SaleStatus status) {
        this.status = status;
    }

    public void addMemo(SaleMemo memo) {
        if (memo == null) {
            return;
        }

        this.memos.add(memo);
        memo.setSale(this);
    }

    public void removeMemo(SaleMemo memo) {
        if (memo == null) {
            return;
        }

        this.memos.remove(memo);
        memo.setSale(null);
    }
}
