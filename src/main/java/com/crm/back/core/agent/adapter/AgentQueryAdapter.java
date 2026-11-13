package com.crm.back.core.agent.adapter;

import com.crm.back.config.annotation.QueryAdapter;
import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.config.exception.PaymentRequiredException;
import com.crm.back.core.ai.AiUsagePeriod;
import com.crm.back.core.ai.AiUsageUnit;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.basic.MemberEntitlement;
import com.crm.back.data.repository.ai.AiUsageRecordRepository;
import com.crm.back.data.repository.basic.MemberEntitlementRepository;
import com.crm.back.data.repository.basic.MemberRepository;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@QueryAdapter
@RequiredArgsConstructor
public class AgentQueryAdapter {

    private final MemberRepository memberRepository;
    private final MemberEntitlementRepository memberEntitlementRepository;
    private final AiUsageRecordRepository aiUsageRecordRepository;

    public Member findMember(UUID memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다."));
    }

    public void validateAiUsageLimit(UUID memberId) {
        MemberEntitlement entitlement = memberEntitlementRepository.findByMemberId(memberId)
                .orElseThrow(() -> new EntityNotFoundException("사용권 정보를 찾을 수 없습니다."));
        AiUsagePeriod period = AiUsagePeriod.currentWeek();
        BigDecimal aiUsage = aiUsageRecordRepository.sumCostUsdByMemberIdAndPeriod(
                memberId,
                period.start(),
                period.end()
        );

        BigDecimal aiUsageLimitUsd = AiUsageUnit.toUsd(entitlement.getAiUsageLimit());

        if (aiUsage.compareTo(aiUsageLimitUsd) >= 0) {
            throw new PaymentRequiredException("AI 사용 한도를 초과했습니다.");
        }
    }
}
