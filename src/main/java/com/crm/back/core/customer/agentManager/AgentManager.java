package com.crm.back.core.customer.agentManager;

import org.springframework.stereotype.Component;

import com.crm.back.core.ai.client.OpenAiClient;
import com.crm.back.core.ai.dto.OpenAiChatResponse;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customer.CustomerAiSummary;
import com.crm.back.data.repository.customer.CustomerAiSummaryRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
@Deprecated(since = "26.10.27")
public class AgentManager {

    
    private final CustomerAiSummaryRepository customerAiSummaryRepository;

    private final CustomerAiSummaryPromptManager customerAiSummaryPromptManager;
    private final OpenAiClient openAiClient;

    public void generateCustomerSummary(Customer customer) {
        String prompt = customerAiSummaryPromptManager.buildCustomerSummaryPrompt(customer);
        log.info("Generating customer summary with OpenAI for customer ID: {}", customer.getId());

        OpenAiChatResponse response = openAiClient.sendPrompt(prompt);
        CustomerAiSummaryResult summaryResult = customerAiSummaryPromptManager.extractSummaryResult(response);

        CustomerAiSummary customerAiSummary = CustomerAiSummary.builder()
                .customer(customer)
                .summary(summaryResult.summary())
                .keyNeeds(summaryResult.keyNeeds())
                .progress(summaryResult.progress())
                .nextAction(summaryResult.nextAction())
                .build();

        customer.addAiSummary(customerAiSummary);
        customerAiSummaryRepository.save(customerAiSummary);
    }
}
