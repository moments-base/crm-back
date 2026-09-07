package com.crm.back.core.organization.controller;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateCustomerStageRequest {
    private String targetCustomerStage; // "new", "active", "repeat", "loyal"
}
