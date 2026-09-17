package com.crm.back.core.sale.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.crm.back.data.entity.customer.Sale;
import com.crm.back.data.entity.customer.SalePriority;
import com.crm.back.data.entity.customer.SaleStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "영업 기회 응답")
public record SaleResponse(
        UUID id,
        UUID teamId,
        UUID customerId,
        String customerName,
        String customerAffiliation,
        String title,
        BigDecimal amount,
        String currency,
        LocalDate deadline,
        SalePriority priority,
        SaleStatus status,
        String summary,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static SaleResponse from(Sale sale) {
        return new SaleResponse(
                sale.getId(),
                sale.getTeam().getId(),
                sale.getCustomer().getId(),
                sale.getCustomer().getName(),
                sale.getCustomer().getAffiliation(),
                sale.getTitle(),
                sale.getAmount(),
                sale.getCurrency(),
                sale.getDeadline(),
                sale.getPriority(),
                sale.getStatus(),
                sale.getSummary(),
                sale.getCreatedAt(),
                sale.getUpdatedAt()
        );
    }
}
