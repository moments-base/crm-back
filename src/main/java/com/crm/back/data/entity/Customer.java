package com.crm.back.data.entity;

import java.util.UUID;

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
@Table(name = "customers")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Customer extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false, comment = "고객 고유 식별자")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", comment = "소속 팀 식별자")
    private Team team;

    @Column(comment = "회사명")
    private String companyName;

    @Column(nullable = false, comment = "고객/담당자 이름")
    private String name;

    @Column(comment = "이메일 주소")
    private String email;

    @Column(comment = "휴대전화 번호")
    private String phone;

    @Column(columnDefinition = "TEXT", comment = "고객 특이사항 및 메모")
    private String memo;

    public void update(String name, String companyName, String email, String phone, String memo, Team team) {
        this.name = name;
        this.companyName = companyName;
        this.email = email;
        this.phone = phone;
        this.memo = memo;
        if (team != null) {
            this.team = team;
        }
    }

    public void updateName(String name) {
        this.name = name;
    }

    public void updateTeam(Team team) {
        this.team = team;
    }
}

