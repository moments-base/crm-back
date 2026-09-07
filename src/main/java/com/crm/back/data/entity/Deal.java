package com.crm.back.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "deals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Deal {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 64)
    private String organizationId;

    @Column(length = 64)
    private String primaryContactId;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(nullable = false, length = 64)
    private String stageId;

    private Long expectedAmount;

    private Double probability;

    @Column(length = 64)
    private String expectedCloseDate;

    private Long actualAmount;

    @Column(length = 64)
    private String closedAt;

    @Column(length = 64)
    private String ownerId;

    @Column(length = 64)
    private String ownerName;

    @Column(length = 256)
    private String nextAction;

    @Column(length = 64)
    private String nextActionAt;

    @Column(nullable = false, length = 32)
    @Builder.Default
    private String status = "open"; // "open", "won", "lost"

    @Column(length = 256)
    private String lostReason;

    @Column(length = 64)
    private String enteredCurrentStageAt;

    @Column(length = 64)
    private String createdAt;

    @Column(length = 64)
    private String updatedAt;

    @Builder.Default
    private Integer version = 1;
}
