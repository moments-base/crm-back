package com.crm.back.data.entity.customer;

public enum CustomerFunnelStatus {
    TEMPORARY("임시 고객"),
    POTENTIAL("잠재 고객"),
    INTERESTED("관심 고객"),
    ACTIVE("활성 고객"),
    LOYAL("충성 고객"),
    LOST("이탈 고객");

    private final String displayName;

    CustomerFunnelStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
