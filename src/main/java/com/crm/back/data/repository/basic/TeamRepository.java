package com.crm.back.data.repository.basic;

import java.util.UUID;

import com.crm.back.data.entity.basic.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TeamRepository extends JpaRepository<Team, UUID> {
}
