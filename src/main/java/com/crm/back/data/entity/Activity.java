package com.crm.back.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "activities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Activity {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 64)
    private String organizationId;

    @Column(length = 64)
    private String contactId;

    @Column(length = 64)
    private String dealId;

    @Column(nullable = false, length = 32)
    private String type; // "meeting", "call", "email", "note", "stage_change"

    @Column(length = 32)
    private String direction; // "inbound", "outbound"

    @Column(length = 256)
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false, length = 64)
    private String occurredAt;

    @Column(nullable = false, length = 64)
    private String createdBy;
}
