package com.crm.back.data.repository.customer;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import com.crm.back.data.entity.customer.CustomerAiSummary;

public interface CustomerAiSummaryRepository extends JpaRepository<CustomerAiSummary, UUID> {

    List<CustomerAiSummary> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);
}
