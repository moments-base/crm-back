package com.crm.back.data.entity.ai;

import com.crm.back.data.entity.basic.BaseEntity;
import com.crm.back.data.entity.basic.Member;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "ai_usage_records")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@SQLDelete(sql = "UPDATE ai_usage_records SET deleted = true WHERE id = ? AND deleted = false")
@SQLRestriction("deleted = false")
public class AiUsageRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(name = "response_id", nullable = false, unique = true, updatable = false, length = 255)
    private String responseId;

    @Column(nullable = false, updatable = false, length = 100)
    private String model;

    @Column(name = "input_tokens", nullable = false, updatable = false)
    private long inputTokens;

    @Column(name = "cached_input_tokens", nullable = false, updatable = false)
    private long cachedInputTokens;

    @Column(name = "cache_write_tokens", nullable = false, updatable = false)
    private long cacheWriteTokens;

    @Column(name = "output_tokens", nullable = false, updatable = false)
    private long outputTokens;

    @Column(name = "reasoning_tokens", nullable = false, updatable = false)
    private long reasoningTokens;

    @Column(name = "total_tokens", nullable = false, updatable = false)
    private long totalTokens;

    @Column(name = "cost_usd", nullable = false, updatable = false, precision = 18, scale = 10)
    private BigDecimal costUsd;
}
