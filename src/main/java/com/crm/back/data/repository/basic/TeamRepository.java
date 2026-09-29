package com.crm.back.data.repository.basic;

import java.util.UUID;

import com.crm.back.data.entity.basic.Team;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team, UUID> {
}
