package com.crm.back.data.repository.team;

public enum PlanType {
    FREE,
    PRO;

    public boolean canAccess(PlanType requiredPlan) {
        return this.ordinal() >= requiredPlan.ordinal();
    }
}
