package com.crm.back.data.entity.sale;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.crm.back.data.entity.basic.BaseEntity;
import com.crm.back.data.entity.basic.Team;
import com.crm.back.data.entity.customer.Customer;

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
    @JoinColumn(name = "team_id", nullable = false, updatable = false, comment = "소속 팀 식별자")
    private Team team;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, comment = "고객 식별자")
    private Customer customer;

    @Column(nullable = false, comment = "영업 기회명")
    private String title;

    @Column(nullable = false, precision = 19, scale = 2, comment = "예상 계약 금액")
    private BigDecimal amount;

    @Column(nullable = false, length = 3, comment = "통화 코드")
    @Builder.Default
    private String currency = "KRW";

    @Column(comment = "마감 예정일")
    private LocalDate deadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, comment = "영업 우선순위")
    @Builder.Default
    private SalePriority priority = SalePriority.MEDIUM;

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

    public void update(
            String title,
            Customer customer,
            BigDecimal amount,
            String currency,
            LocalDate deadline,
            SalePriority priority,
            String summary
    ) {
        this.title = title;
        this.customer = customer;
        this.amount = amount;
        this.currency = currency;
        this.deadline = deadline;
        this.priority = priority;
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
