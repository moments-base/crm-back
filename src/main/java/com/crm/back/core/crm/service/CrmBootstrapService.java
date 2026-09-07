package com.crm.back.core.crm.service;

import com.crm.back.config.DataInitializer;
import com.crm.back.core.crm.controller.CrmBootstrapResponse;
import com.crm.back.data.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CrmBootstrapService {

    private final PipelineStageRepository pipelineStageRepository;
    private final DealRepository dealRepository;
    private final OrganizationRepository organizationRepository;
    private final ContactRepository contactRepository;
    private final ActivityRepository activityRepository;
    private final PurchaseRepository purchaseRepository;
    private final StageTransitionRepository stageTransitionRepository;
    private final DataInitializer dataInitializer;

    public CrmBootstrapResponse getBootstrapData() {
        return CrmBootstrapResponse.builder()
                .salesStages(pipelineStageRepository.findByPipelineIdOrderByPositionAsc("sales"))
                .customerStages(pipelineStageRepository.findByPipelineIdOrderByPositionAsc("customer"))
                .deals(dealRepository.findAll())
                .organizations(organizationRepository.findAll())
                .contacts(contactRepository.findAll())
                .activities(activityRepository.findAllByOrderByOccurredAtDesc())
                .purchases(purchaseRepository.findAll())
                .transitions(stageTransitionRepository.findAllByOrderByChangedAtDesc())
                .build();
    }

    public CrmBootstrapResponse resetData() {
        dataInitializer.resetData();
        return getBootstrapData();
    }
}
