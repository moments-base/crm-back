package com.crm.back.core.customer.event;

import java.util.UUID;

@Deprecated(since = "26.10.27")
public record CustomerSummaryRefreshEvent(UUID customerId) {
}
