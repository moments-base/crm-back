package com.crm.back.data.repository.customerFunnel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.crm.back.data.entity.customerFunnel.CustomerFunnel;
import com.crm.back.data.entity.customerFunnel.CustomerFunnelStatus;

@Repository
public interface CustomerFunnelRepository extends JpaRepository<CustomerFunnel, UUID> {

    List<CustomerFunnel> findByTeamIdOrderByCreatedAtDesc(UUID teamId);

    List<CustomerFunnel> findByTeamIdAndStatusOrderByCreatedAtDesc(UUID teamId, CustomerFunnelStatus status);

    List<CustomerFunnel> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);

    Optional<CustomerFunnel> findByIdAndTeamId(UUID id, UUID teamId);

    Optional<CustomerFunnel> findByIdAndCustomerId(UUID id, UUID customerId);
}
