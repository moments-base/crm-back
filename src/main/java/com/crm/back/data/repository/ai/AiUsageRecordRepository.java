package com.crm.back.data.repository.ai;

import com.crm.back.data.entity.ai.AiUsageRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public interface AiUsageRecordRepository extends JpaRepository<AiUsageRecord, UUID> {

    boolean existsByResponseId(String responseId);

    @Query("""
            SELECT COALESCE(SUM(record.costUsd), 0)
            FROM AiUsageRecord record
            WHERE record.member.id = :memberId
              AND record.createdAt >= :start
              AND record.createdAt < :end
            """)
    BigDecimal sumCostUsdByMemberIdAndPeriod(
            @Param("memberId") UUID memberId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}
