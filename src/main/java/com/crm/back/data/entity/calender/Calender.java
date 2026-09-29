package com.crm.back.data.entity.calender;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import com.crm.back.data.entity.basic.BaseEntity;
import com.crm.back.data.entity.basic.Team;
import com.crm.back.data.entity.customer.Customer;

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

@Entity
@SQLDelete(sql = "UPDATE calenders SET deleted = true WHERE id = ? AND deleted = false")
@SQLRestriction("deleted = false")
@Table(name = "calenders")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Calender extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false, comment = "일정 고유 식별자")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false, updatable = false, comment = "소속 팀 식별자")
    private Team team;

    @Column(nullable = false, comment = "시작 일시")
    private LocalDateTime time;

    @Column(comment = "종료 일시")
    private LocalDateTime endTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", updatable = false, comment = "고객 식별자")
    private Customer customer;

    @Column(nullable = false, comment = "일정 제목")
    private String title;

    @Column(columnDefinition = "TEXT", comment = "일정 내용")
    private String content;

    @Builder.Default
    @Column(nullable = false, comment = "일정 활성화 여부")
    private boolean active = true;

    @Column(columnDefinition = "TEXT", comment = "AI 요약")
    private String aiSummary;

    @Column(columnDefinition = "TEXT", comment = "AI 목적")
    private String aiObjectives;

    @Column(columnDefinition = "TEXT", comment = "AI 고객 상태")
    private String aiCustomerStatus;

    public void update(LocalDateTime time, LocalDateTime endTime, Customer customer, String title, String content) {
        this.time = time;
        this.endTime = endTime;
        this.customer = customer;
        this.title = title;
        this.content = content;
    }

    public void updateAiData(String aiSummary, String aiObjectives, String aiCustomerStatus) {
        this.aiSummary = aiSummary;
        this.aiObjectives = aiObjectives;
        this.aiCustomerStatus = aiCustomerStatus;
    }

    public void activate() {
        this.active = true;
    }
}
