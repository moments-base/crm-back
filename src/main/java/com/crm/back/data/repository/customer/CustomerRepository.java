package com.crm.back.data.repository.customer;

import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customer.CustomerFunnelStatus;
import com.crm.back.data.entity.team.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    List<Customer> findByTeamId(UUID teamId);

    List<Customer> findByTeamIdAndFunnelStatus(UUID teamId, CustomerFunnelStatus funnelStatus);

    long countByTeamIdAndFunnelStatusAndCreatedAtGreaterThanEqual(
            UUID teamId,
            CustomerFunnelStatus funnelStatus,
            java.time.LocalDateTime createdAt
    );

    Optional<Customer> findByIdAndTeamId(UUID id, UUID teamId);

    Optional<Customer> findFirstByTeamIdAndEmailIgnoreCaseOrderByCreatedAtAsc(
            UUID teamId,
            String email
    );

    boolean existsByTeamAndEmailIgnoreCase(Team team, String email);
}
