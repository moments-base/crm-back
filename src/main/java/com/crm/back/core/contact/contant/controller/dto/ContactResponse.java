package com.crm.back.core.contact.contant.controller.dto;

import com.crm.back.data.entity.contact.Contact;
import com.crm.back.data.entity.contact.ContactStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Builder
@Schema(description = "문의 응답")
public record ContactResponse(
        UUID id,
        UUID memberId,
        String source,
        String content,
        String externalId,
        ContactStatus status,
        Map<String, Object> customer,
        Map<String, Object> metadata,
        Map<String, Object> rawData,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ContactResponse from(Contact contact) {
        return ContactResponse.builder()
                .id(contact.getId())
                .memberId(contact.getMember().getId())
                .source(contact.getSource())
                .content(contact.getContent())
                .externalId(contact.getExternalId())
                .status(contact.getStatus())
                .customer(contact.getCustomer())
                .metadata(contact.getMetadata())
                .rawData(contact.getRawData())
                .createdAt(contact.getCreatedAt())
                .updatedAt(contact.getUpdatedAt())
                .build();
    }
}
