package com.crm.back.core.crm.controller;

import com.crm.back.data.entity.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrmBootstrapResponse {
    private List<PipelineStage> salesStages;
    private List<PipelineStage> customerStages;
    private List<Deal> deals;
    private List<Organization> organizations;
    private List<Contact> contacts;
    private List<Activity> activities;
    private List<Purchase> purchases;
    private List<StageTransition> transitions;
}
