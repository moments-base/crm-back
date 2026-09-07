package com.crm.back.core.activity.controller;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateActivityRequest {
    private String organizationId;
    private String contactId;
    private String dealId;
    private String type;
    private String direction;
    private String subject;
    private String content;
    private String occurredAt;
    private String createdBy;
}
