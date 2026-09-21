package com.crm.back.core.customer.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.core.ai.client.OpenAiClient;
import com.crm.back.core.ai.dto.OpenAiChatResponse;
import com.crm.back.core.customer.dto.CustomerResponse.CustomerAiSummaryResponse;
import com.crm.back.core.customer.promptManager.CustomerAiSummaryPromptManager;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customer.CustomerAiSummary;
import com.crm.back.data.repository.customer.CustomerRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service 
@RequiredArgsConstructor 
public class CustomerAiService {

    private final CustomerRepository customerRepository;
    private final CustomerAiSummaryPromptManager customerAiSummaryPromptManager;
    private final OpenAiClient openAiClient;

    @Transactional
    public CustomerAiSummaryResponse getCustomerSummary(UUID teamId, UUID customerId) {
        Customer customer = findCustomer(teamId, customerId);

        String prompt = customerAiSummaryPromptManager.buildCustomerSummaryPrompt(customer);
        log.info("Generating customer summary with OpenAI for customer ID: {}", customerId);

        OpenAiChatResponse response = openAiClient.sendPrompt(prompt);
        String summary = customerAiSummaryPromptManager.extractSummaryContent(response);

        CustomerAiSummary customerAiSummary = CustomerAiSummary.builder()
                .customer(customer)
                .summary(summary)
                .build();

        customer.addAiSummary(customerAiSummary);
        return CustomerAiSummaryResponse.of(customer, summary);
    }

    private Customer findCustomer(UUID teamId, UUID customerId) {
        return customerRepository.findByIdAndTeamId(customerId, teamId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "고객을 찾을 수 없습니다. (ID: " + customerId + ")"));
    }
}
