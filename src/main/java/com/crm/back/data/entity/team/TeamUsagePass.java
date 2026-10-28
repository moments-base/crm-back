package com.crm.back.data.entity.team;

import com.crm.back.data.repository.team.PlanType;
import com.crm.back.data.entity.basic.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "team_usage_passes")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class TeamUsagePass extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false, unique = true)
    private Team team;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PlanType plan = PlanType.BASIC;

    @Column(name = "usable_until")
    private LocalDateTime usableUntil;

    @Column(name = "usable_from", nullable = false)
    private LocalDateTime usableFrom;

    @Builder.Default
    @Column(nullable = false)
    private boolean trial = true;

    public boolean isValid() {
        return usableUntil == null || !LocalDateTime.now().isAfter(usableUntil);
    }

}
