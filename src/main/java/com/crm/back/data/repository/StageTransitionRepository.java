package com.crm.back.data.repository;

import com.crm.back.data.entity.StageTransition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StageTransitionRepository extends JpaRepository<StageTransition, String> {
    List<StageTransition> findByEntityIdOrderByChangedAtDesc(String entityId);
    List<StageTransition> findAllByOrderByChangedAtDesc();
}
