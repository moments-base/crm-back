package com.crm.back.core.manager.adapter;

import com.crm.back.config.annotation.QueryAdapter;
import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.core.ai.AiUsagePeriod;
import com.crm.back.data.entity.basic.MemberEntitlement;
import com.crm.back.data.repository.ai.AiUsageRecordRepository;
import com.crm.back.data.repository.basic.MemberEntitlementRepository;
import com.crm.back.data.repository.contact.ContactRepository;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@QueryAdapter
@RequiredArgsConstructor
public class ManagerQueryAdapter {

    private final MemberEntitlementRepository memberEntitlementRepository;
    private final AiUsageRecordRepository aiUsageRecordRepository;
    private final ContactRepository contactRepository;

    public MemberEntitlement findEntitlement(UUID memberId) {
        return memberEntitlementRepository.findByMemberId(memberId)
                .orElseThrow(() -> new EntityNotFoundException("사용권 정보를 찾을 수 없습니다."));
    }

    public BigDecimal getAiUsageCostUsd(UUID memberId) {
        AiUsagePeriod period = AiUsagePeriod.currentWeek();
        return aiUsageRecordRepository.sumCostUsdByMemberIdAndPeriod(
                memberId,
                period.start(),
                period.end()
        );
    }

    public long getContactCount(UUID memberId) {
        return contactRepository.countByMemberId(memberId);
    }
}
