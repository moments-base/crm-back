package com.crm.back.core.deal.service;

import com.crm.back.core.deal.controller.CreateDealRequest;
import com.crm.back.core.deal.controller.DealTransitionRequest;
import com.crm.back.core.deal.controller.UpdateDealRequest;
import com.crm.back.data.entity.*;
import com.crm.back.data.repository.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DealService {

    private final DealRepository dealRepository;
    private final OrganizationRepository organizationRepository;
    private final PipelineStageRepository pipelineStageRepository;
    private final StageTransitionRepository stageTransitionRepository;
    private final PurchaseRepository purchaseRepository;
    private final ContactRepository contactRepository;
    private final ObjectMapper objectMapper;

    public List<Deal> getAllDeals() {
        return dealRepository.findAll();
    }

    public Optional<Deal> getDealById(String id) {
        return dealRepository.findById(id);
    }

    @Transactional
    public Deal createDeal(CreateDealRequest request) {
        String now = Instant.now().toString();

        // 1. Create or find Organization
        Organization org = Organization.builder()
                .id("org-" + UUID.randomUUID().toString().substring(0, 8))
                .name(request.getOrgName())
                .industry(request.getIndustry() != null ? request.getIndustry() : "B2B 엔터프라이즈")
                .lifecycleStage("lead")
                .healthStatus("normal")
                .ownerId("user-1")
                .ownerName("김민우 (대표)")
                .createdAt(now)
                .updatedAt(now)
                .totalRevenue(0L)
                .purchaseCount(0)
                .build();
        organizationRepository.save(org);

        // 2. Create Contact if provided
        String contactId = null;
        if (request.getContactName() != null && !request.getContactName().isBlank()) {
            contactId = "con-" + UUID.randomUUID().toString().substring(0, 8);
            Contact contact = Contact.builder()
                    .id(contactId)
                    .currentOrganizationId(org.getId())
                    .name(request.getContactName())
                    .jobTitle(request.getContactJobTitle() != null ? request.getContactJobTitle() : "담당자")
                    .decisionRole("champion")
                    .createdAt(now)
                    .updatedAt(now)
                    .build();
            contactRepository.save(contact);
        }

        // 3. Create Deal
        String stageId = request.getStageId() != null ? request.getStageId() : "lead";
        Double probability = 0.1;
        Optional<PipelineStage> stageOpt = pipelineStageRepository.findById(stageId);
        if (stageOpt.isPresent() && stageOpt.get().getDefaultProbability() != null) {
            probability = stageOpt.get().getDefaultProbability();
        }

        Deal deal = Deal.builder()
                .id("deal-" + System.currentTimeMillis())
                .organizationId(org.getId())
                .primaryContactId(contactId)
                .name(request.getName())
                .stageId(stageId)
                .expectedAmount(request.getExpectedAmount() != null ? request.getExpectedAmount() : 20000000L)
                .probability(probability)
                .ownerId("user-1")
                .ownerName("김민우 (대표)")
                .nextAction(request.getNextAction())
                .nextActionAt(request.getNextActionAt())
                .status("open")
                .enteredCurrentStageAt(now)
                .createdAt(now)
                .updatedAt(now)
                .version(1)
                .build();
        dealRepository.save(deal);

        // 4. Initial Transition Event
        StageTransition transition = StageTransition.builder()
                .id("trans-" + System.currentTimeMillis())
                .entityType("deal")
                .entityId(deal.getId())
                .toStageId(stageId)
                .changedBy("김민우 (대표)")
                .changedAt(now)
                .durationInPreviousStageSeconds(0L)
                .reason("신규 리드 등록")
                .build();
        stageTransitionRepository.save(transition);

        return deal;
    }

    @Transactional
    public Deal updateDeal(String dealId, UpdateDealRequest request) {
        Deal deal = dealRepository.findById(dealId)
                .orElseThrow(() -> new IllegalArgumentException("Deal not found: " + dealId));

        if (request.getName() != null) deal.setName(request.getName());
        if (request.getExpectedAmount() != null) deal.setExpectedAmount(request.getExpectedAmount());
        if (request.getProbability() != null) deal.setProbability(request.getProbability());
        if (request.getExpectedCloseDate() != null) deal.setExpectedCloseDate(request.getExpectedCloseDate());
        if (request.getActualAmount() != null) deal.setActualAmount(request.getActualAmount());
        if (request.getNextAction() != null) deal.setNextAction(request.getNextAction());
        if (request.getNextActionAt() != null) deal.setNextActionAt(request.getNextActionAt());
        if (request.getStatus() != null) deal.setStatus(request.getStatus());
        if (request.getLostReason() != null) deal.setLostReason(request.getLostReason());

        deal.setUpdatedAt(Instant.now().toString());
        deal.setVersion(deal.getVersion() + 1);
        return dealRepository.save(deal);
    }

    @Transactional
    public Deal transitionDeal(String dealId, DealTransitionRequest request) {
        Deal deal = dealRepository.findById(dealId)
                .orElseThrow(() -> new IllegalArgumentException("Deal not found: " + dealId));

        String fromStageId = deal.getStageId();
        String targetStageId = request.getTargetStageId();
        String now = Instant.now().toString();

        long durationSeconds = 0;
        try {
            if (deal.getEnteredCurrentStageAt() != null) {
                long prevTime = Instant.parse(deal.getEnteredCurrentStageAt()).toEpochMilli();
                durationSeconds = Math.max(0, (System.currentTimeMillis() - prevTime) / 1000);
            }
        } catch (DateTimeParseException e) {
            log.warn("Could not parse enteredCurrentStageAt: {}", deal.getEnteredCurrentStageAt());
        }

        // Serialize extraData to JSON
        String extraDataJson = null;
        if (request.getExtraData() != null) {
            try {
                extraDataJson = objectMapper.writeValueAsString(request.getExtraData());
            } catch (JsonProcessingException e) {
                log.warn("Failed to serialize extraData", e);
            }
        }

        // 1. Record Stage Transition
        StageTransition transition = StageTransition.builder()
                .id("trans-" + System.currentTimeMillis())
                .entityType("deal")
                .entityId(deal.getId())
                .fromStageId(fromStageId)
                .toStageId(targetStageId)
                .changedBy("김민우 (대표)")
                .changedAt(now)
                .durationInPreviousStageSeconds(durationSeconds)
                .reason(request.getReason())
                .extraDataJson(extraDataJson)
                .build();
        stageTransitionRepository.save(transition);

        // 2. Parse extra data fields if present
        Map<String, Object> extra = request.getExtraData();
        boolean isWon = "won".equals(targetStageId);

        if (extra != null) {
            if (extra.get("expectedAmount") != null) {
                deal.setExpectedAmount(Long.valueOf(extra.get("expectedAmount").toString()));
            }
            if (extra.get("probability") != null) {
                deal.setProbability(Double.valueOf(extra.get("probability").toString()));
            }
            if (extra.get("expectedCloseDate") != null) {
                deal.setExpectedCloseDate(extra.get("expectedCloseDate").toString());
            }
            if (extra.get("actualAmount") != null) {
                deal.setActualAmount(Long.valueOf(extra.get("actualAmount").toString()));
            }
            if (extra.get("nextAction") != null) {
                deal.setNextAction(extra.get("nextAction").toString());
            }
            if (extra.get("nextActionAt") != null) {
                deal.setNextActionAt(extra.get("nextActionAt").toString());
            }
        }

        // 3. Update Deal Stage and Status
        deal.setStageId(targetStageId);
        deal.setEnteredCurrentStageAt(now);
        deal.setUpdatedAt(now);
        deal.setVersion(deal.getVersion() + 1);

        if (isWon) {
            deal.setStatus("won");
            deal.setClosedAt(now);
            if (deal.getActualAmount() == null) {
                deal.setActualAmount(deal.getExpectedAmount() != null ? deal.getExpectedAmount() : 20000000L);
            }
        }

        Deal savedDeal = dealRepository.save(deal);

        // 4. Automated Dual Funnel Logic: Promote Organization when deal is Won (First Purchase)
        if (isWon) {
            Organization org = organizationRepository.findById(deal.getOrganizationId()).orElse(null);
            if (org != null) {
                long contractAmount = deal.getActualAmount() != null ? deal.getActualAmount() : 20000000L;
                String productName = "엔터프라이즈 솔루션 라이선스";
                String contractDate = now;
                String contractStartedAt = now;
                String contractEndedAt = null;

                if (extra != null) {
                    if (extra.get("productName") != null) productName = extra.get("productName").toString();
                    if (extra.get("contractDate") != null) contractDate = extra.get("contractDate").toString();
                    if (extra.get("contractStartedAt") != null) contractStartedAt = extra.get("contractStartedAt").toString();
                    if (extra.get("contractEndedAt") != null) contractEndedAt = extra.get("contractEndedAt").toString();
                }

                // Create Purchase record
                Purchase purchase = Purchase.builder()
                        .id("pur-" + System.currentTimeMillis())
                        .organizationId(org.getId())
                        .dealId(deal.getId())
                        .productName(productName)
                        .amount(contractAmount)
                        .purchasedAt(contractDate)
                        .contractStartedAt(contractStartedAt)
                        .contractEndedAt(contractEndedAt)
                        .renewalExpectedAt(contractEndedAt)
                        .type("first_purchase")
                        .build();
                purchaseRepository.save(purchase);

                // Promote Organization to Customer Lifecycle
                org.setLifecycleStage("customer");
                org.setCustomerStage("new");
                org.setHealthStatus("normal");
                org.setTotalRevenue((org.getTotalRevenue() != null ? org.getTotalRevenue() : 0L) + contractAmount);
                org.setPurchaseCount((org.getPurchaseCount() != null ? org.getPurchaseCount() : 0) + 1);
                org.setLastPurchaseAt(now);
                if (contractEndedAt != null) {
                    org.setRenewalExpectedAt(contractEndedAt);
                }
                org.setUpdatedAt(now);
                organizationRepository.save(org);
            }
        }

        return savedDeal;
    }
}
