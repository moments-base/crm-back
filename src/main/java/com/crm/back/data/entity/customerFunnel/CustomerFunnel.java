package com.crm.back.data.entity.customerFunnel;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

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
@SQLDelete(sql = "UPDATE customer_funnels SET deleted = true WHERE id = ? AND deleted = false")
@SQLRestriction("deleted = false")
@Table(name = "customer_funnels")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class CustomerFunnel extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false, comment = "고객 퍼널 고유 식별자")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false, updatable = false, comment = "소속 팀 식별자")
    private Team team;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, comment = "고객 식별자")
    private Customer customer;

    @Column(nullable = false, comment = "퍼널 활동/기회명")
    private String title;

    @Column(comment = "목표/전환 예정일")
    private LocalDate targetDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, comment = "퍼널 우선순위")
    @Builder.Default
    private CustomerFunnelPriority priority = CustomerFunnelPriority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, comment = "고객 퍼널 진행 단계")
    @Builder.Default
    private CustomerFunnelStatus status = CustomerFunnelStatus.POTENTIAL;

    @Column(columnDefinition = "TEXT", comment = "퍼널 요약")
    private String summary;

    @Builder.Default
    @OneToMany(mappedBy = "customerFunnel", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt DESC")
    private List<CustomerFunnelMemo> memos = new ArrayList<>();

    public void update(
            String title,
            Customer customer,
            LocalDate targetDate,
            CustomerFunnelPriority priority,
            String summary
    ) {
        this.title = title;
        this.customer = customer;
        this.targetDate = targetDate;
        this.priority = priority;
        this.summary = summary;
    }

    public void changeStatus(CustomerFunnelStatus status) {
        this.status = status;
    }

    public void addMemo(CustomerFunnelMemo memo) {
        if (memo == null) {
            return;
        }

        this.memos.add(memo);
        memo.setCustomerFunnel(this);
    }

    public void removeMemo(CustomerFunnelMemo memo) {
        if (memo == null) {
            return;
        }

        this.memos.remove(memo);
        memo.setCustomerFunnel(null);
    }
}
