package com.crm.back.core.manager.service;

import com.crm.back.core.ai.AiUsageUnit;
import com.crm.back.core.manager.adapter.ManagerQueryAdapter;
import com.crm.back.core.manager.controller.dto.ManagerUsageResponse;
import com.crm.back.data.entity.basic.MemberEntitlement;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ManagerService {

    private final ManagerQueryAdapter managerQueryAdapter;

    public ManagerUsageResponse getUsage(UUID memberId) {
        MemberEntitlement entitlement = managerQueryAdapter.findEntitlement(memberId);
        BigDecimal aiUsageCostUsd = managerQueryAdapter.getAiUsageCostUsd(memberId);
        BigDecimal aiUsage = AiUsageUnit.fromUsd(aiUsageCostUsd);
        long contactCount = managerQueryAdapter.getContactCount(memberId);

        return ManagerUsageResponse.of(aiUsage, contactCount, entitlement);
    }
}
