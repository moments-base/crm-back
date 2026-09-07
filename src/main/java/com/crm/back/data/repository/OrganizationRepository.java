package com.crm.back.data.repository;

import com.crm.back.data.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, String> {
    List<Organization> findByLifecycleStage(String lifecycleStage);
    List<Organization> findByCustomerStage(String customerStage);
}
