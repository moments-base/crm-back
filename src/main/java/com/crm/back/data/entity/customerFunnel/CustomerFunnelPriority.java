package com.crm.back.data.entity.customerFunnel;

public enum CustomerFunnelPriority {
    HIGH("높음"),
    MEDIUM("보통"),
    LOW("낮음");

    private final String displayName;

    CustomerFunnelPriority(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
