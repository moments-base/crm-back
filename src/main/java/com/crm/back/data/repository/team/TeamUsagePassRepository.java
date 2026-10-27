package com.crm.back.data.repository.team;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.crm.back.data.entity.team.TeamUsagePass;

public interface TeamUsagePassRepository extends JpaRepository<TeamUsagePass, UUID> {

    Optional<TeamUsagePass> findByTeamId(UUID teamId);
}
