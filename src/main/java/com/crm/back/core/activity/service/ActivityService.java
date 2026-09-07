package com.crm.back.core.activity.service;

import com.crm.back.core.activity.controller.CreateActivityRequest;
import com.crm.back.data.entity.Activity;
import com.crm.back.data.entity.Organization;
import com.crm.back.data.repository.ActivityRepository;
import com.crm.back.data.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final OrganizationRepository organizationRepository;

    public List<Activity> getAllActivities() {
        return activityRepository.findAllByOrderByOccurredAtDesc();
    }

    public List<Activity> getActivitiesByOrganization(String organizationId) {
        return activityRepository.findByOrganizationIdOrderByOccurredAtDesc(organizationId);
    }

    @Transactional
    public Activity createActivity(CreateActivityRequest request) {
        String now = Instant.now().toString();
        String occurredAt = request.getOccurredAt() != null ? request.getOccurredAt() : now;

        Activity activity = Activity.builder()
                .id("act-" + System.currentTimeMillis())
                .organizationId(request.getOrganizationId())
                .contactId(request.getContactId())
                .dealId(request.getDealId())
                .type(request.getType() != null ? request.getType() : "meeting")
                .direction(request.getDirection())
                .subject(request.getSubject())
                .content(request.getContent())
                .occurredAt(occurredAt)
                .createdBy(request.getCreatedBy() != null ? request.getCreatedBy() : "김민우 (대표)")
                .build();

        Activity saved = activityRepository.save(activity);

        // Update Organization contact timestamps
        if (request.getOrganizationId() != null) {
            organizationRepository.findById(request.getOrganizationId()).ifPresent(org -> {
                if ("inbound".equalsIgnoreCase(request.getDirection())) {
                    org.setLastInboundAt(occurredAt);
                } else if ("outbound".equalsIgnoreCase(request.getDirection())) {
                    org.setLastOutboundAt(occurredAt);
                }
                if ("meeting".equalsIgnoreCase(request.getType())) {
                    org.setLastMeetingAt(occurredAt);
                }
                org.setUpdatedAt(now);
                organizationRepository.save(org);
            });
        }

        return saved;
    }
}
