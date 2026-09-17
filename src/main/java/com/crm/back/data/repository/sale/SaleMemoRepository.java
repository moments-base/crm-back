package com.crm.back.data.repository.sale;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.crm.back.data.entity.sale.SaleMemo;

@Repository
public interface SaleMemoRepository extends JpaRepository<SaleMemo, UUID> {

    List<SaleMemo> findBySaleIdOrderByCreatedAtDesc(UUID saleId);

    Optional<SaleMemo> findByIdAndSaleId(UUID id, UUID saleId);
}
