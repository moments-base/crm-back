package com.crm.back.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "purchases")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Purchase {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 64)
    private String organizationId;

    @Column(length = 64)
    private String dealId;

    @Column(nullable = false, length = 128)
    private String productName;

    @Column(nullable = false)
    private Long amount;

    @Column(nullable = false, length = 64)
    private String purchasedAt;

    @Column(length = 64)
    private String contractStartedAt;

    @Column(length = 64)
    private String contractEndedAt;

    @Column(length = 64)
    private String renewalExpectedAt;

    @Column(nullable = false, length = 32)
    private String type; // "first_purchase", "repurchase", "upsell"
}
