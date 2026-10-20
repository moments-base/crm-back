package com.crm.back.core.mail.google.send.controller.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.crm.back.data.entity.mail.GmailBulkMessage;
import com.crm.back.data.entity.mail.GmailMessage;

import lombok.Builder;

public class GmailBulkMessageResponse {

    @Builder
    public record ListItem(
            UUID bulkMessageId,
            String title,
            String description,
            LocalDateTime createdAt
    ) {
        public static ListItem from(GmailBulkMessage bulkMessage) {
            return ListItem.builder()
                    .bulkMessageId(bulkMessage.getId())
                    .title(bulkMessage.getTitle())
                    .description(bulkMessage.getDescription())
                    .createdAt(bulkMessage.getCreatedAt())
                    .build();
        }
    }

    @Builder
    public record Detail(
            UUID bulkMessageId,
            String title,
            String description,
            LocalDateTime createdAt,
            List<GmailMessageListResponse> messages
    ) {
        public static Detail from(
                GmailBulkMessage bulkMessage,
                List<GmailMessage> messages,
                Set<UUID> repliedMessageIds
        ) {
            return Detail.builder()
                    .bulkMessageId(bulkMessage.getId())
                    .title(bulkMessage.getTitle())
                    .description(bulkMessage.getDescription())
                    .createdAt(bulkMessage.getCreatedAt())
                    .messages(messages.stream()
                            .map(message -> GmailMessageListResponse.from(
                                    message,
                                    repliedMessageIds.contains(message.getId())
                            ))
                            .toList())
                    .build();
        }
    }
}
