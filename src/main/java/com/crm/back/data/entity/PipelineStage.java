package com.crm.back.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "pipeline_stages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PipelineStage {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 32)
    private String pipelineId; // "sales" or "customer"

    @Column(nullable = false, length = 64)
    private String name;

    @Column(nullable = false)
    private Integer position;

    private Double defaultProbability;

    @Column(length = 32)
    private String color;

    private Boolean isWonStage;

    private Boolean isLostStage;

    private Integer maxDaysWarning;
}
