package com.crm.back.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "contacts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Contact {

    @Id
    @Column(length = 64)
    private String id;

    @Column(length = 64)
    private String currentOrganizationId;

    @Column(nullable = false, length = 64)
    private String name;

    @Column(length = 128)
    private String email;

    @Column(length = 32)
    private String phone;

    @Column(length = 64)
    private String jobTitle;

    @Column(length = 32)
    private String decisionRole; // "champion", "decision_maker", "influencer", "blocker", "user"

    @Column(length = 64)
    private String createdAt;

    @Column(length = 64)
    private String updatedAt;
}
