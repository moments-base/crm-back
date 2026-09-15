package com.crm.back.data.repository.customer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.crm.back.data.entity.customer.CustomerMemo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerMemoRepository extends JpaRepository<CustomerMemo, UUID> {

    List<CustomerMemo> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);

    Optional<CustomerMemo> findByIdAndCustomerId(UUID id, UUID customerId);
}
