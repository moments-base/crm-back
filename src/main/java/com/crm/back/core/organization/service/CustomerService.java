package com.crm.back.core.organization.service;

import com.crm.back.data.entity.Activity;
import com.crm.back.data.entity.Organization;
import com.crm.back.data.repository.ActivityRepository;
import com.crm.back.data.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final OrganizationRepository organizationRepository;
    private final ActivityRepository activityRepository;

    public List<Organization> getAllOrganizations() {
        return organizationRepository.findAll();
    }

    public Optional<Organization> getOrganizationById(String id) {
        return organizationRepository.findById(id);
    }

    @Transactional
    public Organization updateCustomerStage(String orgId, String targetCustomerStage) {
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        String fromStage = org.getCustomerStage();
        String now = Instant.now().toString();

        org.setCustomerStage(targetCustomerStage);
        org.setUpdatedAt(now);
        Organization saved = organizationRepository.save(org);

        // Record stage change activity
        Activity activity = Activity.builder()
                .id("act-" + System.currentTimeMillis())
                .organizationId(org.getId())
                .type("stage_change")
                .subject("고객 단계 이동: " + (fromStage != null ? fromStage : "신규") + " -> " + targetCustomerStage)
                .occurredAt(now)
                .createdBy("김민우 (대표)")
                .build();
        activityRepository.save(activity);

        return saved;
    }

    @Transactional
    public Organization updateOrganization(String orgId, Organization updates) {
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        if (updates.getName() != null) org.setName(updates.getName());
        if (updates.getIndustry() != null) org.setIndustry(updates.getIndustry());
        if (updates.getWebsite() != null) org.setWebsite(updates.getWebsite());
        if (updates.getHealthStatus() != null) org.setHealthStatus(updates.getHealthStatus());
        if (updates.getRenewalExpectedAt() != null) org.setRenewalExpectedAt(updates.getRenewalExpectedAt());

        org.setUpdatedAt(Instant.now().toString());
        return organizationRepository.save(org);
    }
}
