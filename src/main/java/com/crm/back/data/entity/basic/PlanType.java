package com.crm.back.data.entity.basic;

public enum PlanType {
    BASIC;

    public boolean canAccess(PlanType requiredPlan) {
        return this == requiredPlan;
    }
}
