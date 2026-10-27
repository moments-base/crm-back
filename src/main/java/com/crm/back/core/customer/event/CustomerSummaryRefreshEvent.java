package com.crm.back.core.customer.event;

import java.util.UUID;

public record CustomerSummaryRefreshEvent(UUID customerId) {
}
