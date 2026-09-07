package com.crm.back.data.repository;

import com.crm.back.data.entity.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, String> {
    List<Purchase> findByOrganizationId(String organizationId);
    List<Purchase> findByDealId(String dealId);
}
