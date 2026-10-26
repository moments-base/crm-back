package com.crm.back.core.customer.event;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Deprecated(since = "26.10.27")
@Component
@RequiredArgsConstructor
public class CustomerSummaryEventPublisher {

    private final ApplicationEventPublisher eventPublisher;

    public void publish(UUID customerId) {
        return;
//        if (customerId != null) {
//            eventPublisher.publishEvent(new CustomerSummaryRefreshEvent(customerId));
//        }
    }

    public void publish(UUID previousCustomerId, UUID currentCustomerId) {
        publish(previousCustomerId);
        if (currentCustomerId != null && !currentCustomerId.equals(previousCustomerId)) {
            publish(currentCustomerId);
        }
    }

}
