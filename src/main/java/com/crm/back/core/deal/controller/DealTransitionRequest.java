package com.crm.back.core.deal.controller;

import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DealTransitionRequest {
    private String targetStageId;
    private String reason;
    private Map<String, Object> extraData;
}
