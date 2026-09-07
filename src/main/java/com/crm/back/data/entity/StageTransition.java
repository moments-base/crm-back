package com.crm.back.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "stage_transitions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StageTransition {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 32)
    private String entityType; // "deal" or "organization"

    @Column(nullable = false, length = 64)
    private String entityId;

    @Column(length = 64)
    private String fromStageId;

    @Column(nullable = false, length = 64)
    private String toStageId;

    @Column(nullable = false, length = 64)
    private String changedBy;

    @Column(nullable = false, length = 64)
    private String changedAt;

    private Long durationInPreviousStageSeconds;

    @Column(length = 512)
    private String reason;

    @Column(columnDefinition = "TEXT")
    private String extraDataJson;
}
