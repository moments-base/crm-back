package com.crm.back.data.entity.team;

import com.crm.back.data.entity.basic.BaseEntity;
import com.crm.back.data.entity.basic.Member;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@SQLDelete(sql = "UPDATE teams SET deleted = true WHERE id = ? AND deleted = false")
@SQLRestriction("deleted = false")
@Table(name = "teams")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Team extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false, comment = "팀 고유 식별자")
    private UUID id;

    @Column(nullable = false, comment = "팀/워크스페이스 이름")
    private String name;

    public void updateName(String name) {
        if (name != null && !name.isBlank()) {
            this.name = name;
        }
    }

    @Builder.Default
    @OneToMany(mappedBy = "team")
    private List<TeamMember> teamMemberList = new ArrayList<>();

    public void addMember(Member member) {
        TeamMember teamMember = TeamMember.builder()
                .team(this)
                .member(member)
                .build();
        this.teamMemberList.add(teamMember);
    }

    @OneToOne(mappedBy = "team")
    private TeamUsagePass usagePass;

    public void settingDefaultUsagePass() {
        LocalDateTime trialStartedAt = LocalDateTime.now();
        this.usagePass = TeamUsagePass.builder()
                .team(this)
                .usableFrom(trialStartedAt)
                .usableUntil(trialStartedAt.plusDays(7))
                .trial(true)
                .build();
    }

}
