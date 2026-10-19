package com.crm.back.core.customerFunnel.controller.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.crm.back.data.entity.customerFunnel.CustomerFunnel;
import com.crm.back.data.entity.customerFunnel.CustomerFunnelPriority;
import com.crm.back.data.entity.customerFunnel.CustomerFunnelStatus;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "고객 퍼널 응답")
public record CustomerFunnelResponse(
        UUID id,
        UUID teamId,
        UUID customerId,
        String customerName,
        String customerAffiliation,
        String title,
        LocalDate targetDate,
        CustomerFunnelPriority priority,
        CustomerFunnelStatus status,
        String summary,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CustomerFunnelResponse from(CustomerFunnel funnel) {
        return new CustomerFunnelResponse(
                funnel.getId(),
                funnel.getTeam().getId(),
                funnel.getCustomer().getId(),
                funnel.getCustomer().getName(),
                funnel.getCustomer().getAffiliation(),
                funnel.getTitle(),
                funnel.getTargetDate(),
                funnel.getPriority(),
                funnel.getStatus(),
                funnel.getSummary(),
                funnel.getCreatedAt(),
                funnel.getUpdatedAt()
        );
    }
}
