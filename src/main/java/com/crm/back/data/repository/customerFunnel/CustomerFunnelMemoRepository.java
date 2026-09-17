package com.crm.back.data.repository.customerFunnel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.crm.back.data.entity.customerFunnel.CustomerFunnelMemo;

@Repository
public interface CustomerFunnelMemoRepository extends JpaRepository<CustomerFunnelMemo, UUID> {

    List<CustomerFunnelMemo> findByCustomerFunnelIdOrderByCreatedAtDesc(UUID customerFunnelId);

    Optional<CustomerFunnelMemo> findByIdAndCustomerFunnelId(UUID id, UUID customerFunnelId);
}
