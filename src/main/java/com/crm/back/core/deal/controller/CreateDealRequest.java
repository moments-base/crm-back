package com.crm.back.core.deal.controller;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateDealRequest {
    private String name;
    private String orgName;
    private String industry;
    private String stageId;
    private Long expectedAmount;
    private String contactName;
    private String contactJobTitle;
    private String nextAction;
    private String nextActionAt;
}
