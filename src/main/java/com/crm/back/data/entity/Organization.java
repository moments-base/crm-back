package com.crm.back.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "organizations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Organization {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(length = 256)
    private String website;

    @Column(length = 128)
    private String industry;

    private Integer employeeCount;

    @Column(nullable = false, length = 32)
    private String lifecycleStage; // "lead" or "customer"

    @Column(length = 32)
    private String customerStage; // "new", "active", "repeat", "loyal"

    @Column(length = 32)
    private String healthStatus; // "normal", "attention", "risk", "churned"

    @Builder.Default
    private Long totalRevenue = 0L;

    @Builder.Default
    private Integer purchaseCount = 0;

    @Column(length = 64)
    private String lastPurchaseAt;

    @Column(length = 64)
    private String renewalExpectedAt;

    @Column(length = 64)
    private String lastInboundAt;

    @Column(length = 64)
    private String lastOutboundAt;

    @Column(length = 64)
    private String lastMeetingAt;

    @Column(length = 64)
    private String ownerId;

    @Column(length = 64)
    private String ownerName;

    @Column(length = 64)
    private String createdAt;

    @Column(length = 64)
    private String updatedAt;
}
