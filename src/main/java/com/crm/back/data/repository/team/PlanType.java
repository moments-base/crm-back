package com.crm.back.data.repository.team;

public enum PlanType {
    BASIC;

    public boolean canAccess(PlanType requiredPlan) {
        return this.ordinal() >= requiredPlan.ordinal();
    }
}
