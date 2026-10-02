package com.crm.back.data.repository.team;

import java.util.UUID;

import com.crm.back.data.entity.team.Team;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team, UUID> {
}
