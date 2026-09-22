package com.crm.back.core.customer.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.core.ai.client.OpenAiClient;
import com.crm.back.core.ai.dto.OpenAiChatResponse;
import com.crm.back.core.customer.dto.CustomerAiResponse.CustomerAiSummaryResponse;
import com.crm.back.core.customer.promptManager.CustomerAiSummaryPromptManager;
import com.crm.back.core.customer.promptManager.CustomerAiSummaryResult;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customer.CustomerAiSummary;
import com.crm.back.data.repository.basic.TeamMemberRepository;
import com.crm.back.data.repository.customer.CustomerAiSummaryRepository;
import com.crm.back.data.repository.customer.CustomerRepository;
import com.crm.back.secret.dto.AuthMemberData;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service 
@RequiredArgsConstructor 
public class CustomerAiService {

    private final CustomerRepository customerRepository;
    private final CustomerAiSummaryRepository customerAiSummaryRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final CustomerAiSummaryPromptManager customerAiSummaryPromptManager;
    private final OpenAiClient openAiClient;

    @Transactional(readOnly = true)
    public List<CustomerAiSummaryResponse> getCustomerSummary(
        UUID teamId,
        UUID customerId,
        AuthMemberData authMemberData
    ) {
        Customer customer = findCustomer(teamId, customerId, authMemberData);

        return customerAiSummaryRepository.findByCustomerIdOrderByCreatedAtDesc(customer.getId())
                .stream()
                .map(CustomerAiSummaryResponse::from)
                .toList();
    }

    @Transactional
    public CustomerAiSummaryResponse generateCustomerSummary(
        UUID teamId,
        UUID customerId,
        AuthMemberData authMemberData
    ) {
        Customer customer = findCustomer(teamId, customerId, authMemberData);

        String prompt = customerAiSummaryPromptManager.buildCustomerSummaryPrompt(customer);
        log.info("Generating customer summary with OpenAI for customer ID: {}", customerId);

        OpenAiChatResponse response = openAiClient.sendPrompt(prompt);
        CustomerAiSummaryResult summaryResult = customerAiSummaryPromptManager.extractSummaryResult(response);

        CustomerAiSummary customerAiSummary = CustomerAiSummary.builder()
                .customer(customer)
                .keyNeeds(summaryResult.keyNeeds())
                .progress(summaryResult.progress())
                .nextAction(summaryResult.nextAction())
                .build();

        customer.addAiSummary(customerAiSummary);
        CustomerAiSummary savedSummary = customerAiSummaryRepository.save(customerAiSummary);
        return CustomerAiSummaryResponse.from(savedSummary);
    }

    private Customer findCustomer(
        UUID teamId,
        UUID customerId,
        AuthMemberData authMemberData
    ) {
        validateTeamMembership(teamId, authMemberData.id());

        return customerRepository.findByIdAndTeamId(customerId, teamId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "고객을 찾을 수 없습니다. (ID: " + customerId + ")"));
    }

    private void validateTeamMembership(UUID teamId, UUID memberId) {
        if (!teamMemberRepository.existsByTeamIdAndMemberId(teamId, memberId)) {
            throw new ForbiddenException("해당 팀에 대한 접근 권한이 없습니다.");
        }
    }
}
