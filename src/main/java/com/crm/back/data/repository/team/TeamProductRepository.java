package com.crm.back.data.repository.team;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.crm.back.data.entity.team.TeamProduct;

public interface TeamProductRepository extends JpaRepository<TeamProduct, UUID> {

    List<TeamProduct> findByTeamIdOrderByCreatedAtDesc(UUID teamId);

    Optional<TeamProduct> findByIdAndTeamId(UUID id, UUID teamId);
}
