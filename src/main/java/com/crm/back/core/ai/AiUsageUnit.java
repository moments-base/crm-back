package com.crm.back.core.ai;

import java.math.BigDecimal;

public final class AiUsageUnit {

    private static final BigDecimal USD_PER_UNIT = new BigDecimal("0.0001");

    private AiUsageUnit() {
    }

    public static BigDecimal toUsd(long usage) {
        return USD_PER_UNIT.multiply(BigDecimal.valueOf(usage));
    }

    public static BigDecimal fromUsd(BigDecimal costUsd) {
        return costUsd.movePointRight(4);
    }
}
