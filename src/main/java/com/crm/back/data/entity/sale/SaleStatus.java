package com.crm.back.data.entity.sale;

public enum SaleStatus {
    LEAD,                 // 신규 리드
    REVIEW,               // 검토 중
    PROPOSAL_NEGOTIATION, // 제안·협상
    WON,                  // 계약 완료
    LOST                  // 계약 실패
}
