package com.crm.back.core.customer.event;

import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CustomerSummaryEventPublisher {

    private final ApplicationEventPublisher eventPublisher;

    public void publish(UUID customerId) {
        if (customerId != null) {
            eventPublisher.publishEvent(new CustomerSummaryRefreshEvent(customerId));
        }
    }

    public void publish(UUID previousCustomerId, UUID currentCustomerId) {
        publish(previousCustomerId);
        if (currentCustomerId != null && !currentCustomerId.equals(previousCustomerId)) {
            publish(currentCustomerId);
        }
    }

}
