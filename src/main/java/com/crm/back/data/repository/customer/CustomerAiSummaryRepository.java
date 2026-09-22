package com.crm.back.data.repository.customer;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.crm.back.data.entity.customer.CustomerAiSummary;

@Repository
public interface CustomerAiSummaryRepository extends JpaRepository<CustomerAiSummary, UUID> {

    List<CustomerAiSummary> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);
}
