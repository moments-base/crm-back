package com.crm.back.core.deal.controller;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateDealRequest {
    private String name;
    private Long expectedAmount;
    private Double probability;
    private String expectedCloseDate;
    private Long actualAmount;
    private String nextAction;
    private String nextActionAt;
    private String status;
    private String lostReason;
}
