package com.crm.back.data.entity.team;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import com.crm.back.data.entity.basic.BaseEntity;
import com.crm.back.data.entity.customer.Customer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@SQLDelete(sql = "UPDATE teams SET deleted = true WHERE id = ? AND deleted = false")
@SQLRestriction("deleted = false")
@Table(name = "teams")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Team extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false, comment = "팀 고유 식별자")
    private UUID id;

    @Column(nullable = false, comment = "팀/워크스페이스 이름")
    private String name;

    public void updateName(String name) {
        if (name != null && !name.isBlank()) {
            this.name = name;
        }
    }

    @Builder.Default
    @OneToMany(mappedBy = "team")
    private List<Customer> customers = new ArrayList<>();

    @OneToOne(mappedBy = "team", fetch = FetchType.LAZY)
    private TeamUsagePass usagePass;

    public void addCustomer(Customer customer) {
        if (customer == null) {
            return;
        }

        this.customers.add(customer);
        customer.setTeam(this);
    }

    @OrderBy("createdAt DESC")
    @Builder.Default
    @OneToMany(mappedBy = "team")
    private List<TeamProduct> teamProducts = new ArrayList<>();

    public void addTeamProduct(TeamProduct teamProduct) {
        if (teamProduct == null) {
            return;
        }

        this.teamProducts.add(teamProduct);
        teamProduct.setTeam(this);
    }
}
