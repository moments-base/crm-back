package com.crm.back.data.repository.customer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.crm.back.data.entity.customer.Sale;
import com.crm.back.data.entity.customer.SaleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SaleRepository extends JpaRepository<Sale, UUID> {

    List<Sale> findByTeamIdOrderByCreatedAtDesc(UUID teamId);

    List<Sale> findByTeamIdAndStatusOrderByCreatedAtDesc(UUID teamId, SaleStatus status);

    Optional<Sale> findByIdAndTeamId(UUID id, UUID teamId);
}
