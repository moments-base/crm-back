package com.crm.back.data.repository;

import com.crm.back.data.entity.Deal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DealRepository extends JpaRepository<Deal, String> {
    List<Deal> findByStageId(String stageId);
    List<Deal> findByOrganizationId(String organizationId);
    List<Deal> findByStatus(String status);
}
