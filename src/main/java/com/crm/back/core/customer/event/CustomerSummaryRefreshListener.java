package com.crm.back.core.customer.event;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.crm.back.core.customer.agentManager.AgentManager;
import com.crm.back.data.repository.customer.CustomerRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
@Deprecated(since = "26.10.27")
public class CustomerSummaryRefreshListener {

    private final CustomerRepository customerRepository;
    private final AgentManager agentManager;

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void refresh(CustomerSummaryRefreshEvent event) {
        customerRepository.findById(event.customerId()).ifPresentOrElse(
                agentManager::generateCustomerSummary,
                () -> log.warn("AI 요약을 갱신할 고객을 찾을 수 없습니다. customerId={}", event.customerId())
        );
    }
}
