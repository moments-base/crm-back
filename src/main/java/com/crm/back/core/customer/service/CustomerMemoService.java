package com.crm.back.core.customer.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.core.ai.client.OpenAiClient;
import com.crm.back.core.ai.dto.OpenAiChatResponse;
import com.crm.back.core.customer.dto.CustomerMemoRequest.Create;
import com.crm.back.core.customer.dto.CustomerMemoRequest.Update;
import com.crm.back.core.customer.dto.CustomerMemoResponse;
import com.crm.back.core.customer.promptManager.CustomerAiSummaryPromptManager;
import com.crm.back.core.customer.promptManager.CustomerAiSummaryResult;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customer.CustomerAiSummary;
import com.crm.back.data.entity.customer.CustomerMemo;
import com.crm.back.data.repository.basic.TeamMemberRepository;
import com.crm.back.data.repository.customer.CustomerAiSummaryRepository;
import com.crm.back.data.repository.customer.CustomerMemoRepository;
import com.crm.back.data.repository.customer.CustomerRepository;
import com.crm.back.secret.dto.AuthMemberData;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerMemoService {

    private final CustomerRepository customerRepository;
    private final CustomerMemoRepository customerMemoRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final CustomerAiSummaryRepository customerAiSummaryRepository;

    private final CustomerAiSummaryPromptManager customerAiSummaryPromptManager;
    private final OpenAiClient openAiClient;

    @Transactional
    public CustomerMemoResponse create(
            UUID teamId,
            UUID customerId,
            Create request,
            AuthMemberData authMemberData) {
        Customer customer = findCustomer(teamId, customerId, authMemberData);
        CustomerMemo memo = CustomerMemo.builder()
                .content(request.content())
                .build();

        customer.addMemo(memo);
        CustomerMemo savedMemo = customerMemoRepository.save(memo);

        generateCustomerSummary(customer);

        return CustomerMemoResponse.from(savedMemo);
    }

    @Transactional(readOnly = true)
    public List<CustomerMemoResponse> getAll(
            UUID teamId,
            UUID customerId,
            AuthMemberData authMemberData) {
        Customer customer = findCustomer(teamId, customerId, authMemberData);
        return customer.getMemos().stream()
                .map(CustomerMemoResponse::from)
                .toList();
    }

    @Transactional
    public CustomerMemoResponse update(
            UUID teamId,
            UUID customerId,
            UUID memoId,
            Update request,
            AuthMemberData authMemberData) {
        Customer customer = findCustomer(teamId, customerId, authMemberData);
        CustomerMemo memo = findMemo(customerId, memoId);
        memo.updateContent(request.content());

        generateCustomerSummary(customer);

        return CustomerMemoResponse.from(memo);
    }

    @Transactional
    public void delete(
            UUID teamId,
            UUID customerId,
            UUID memoId,
            AuthMemberData authMemberData) {
        Customer customer = findCustomer(teamId, customerId, authMemberData);
        CustomerMemo memo = findMemo(customerId, memoId);
        customer.removeMemo(memo);

        generateCustomerSummary(customer);
    }

    private void generateCustomerSummary(
            Customer customer) {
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

    private Customer findCustomer(
            UUID teamId,
            UUID customerId,
            AuthMemberData authMemberData) {
        validateTeamMembership(teamId, authMemberData.id());

        return customerRepository.findByIdAndTeamId(customerId, teamId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "고객을 찾을 수 없습니다. (ID: " + customerId + ")"));
    }

    private CustomerMemo findMemo(UUID customerId, UUID memoId) {
        return customerMemoRepository.findByIdAndCustomerId(memoId, customerId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "고객 메모를 찾을 수 없습니다. (ID: " + memoId + ")"));
    }

    private void validateTeamMembership(UUID teamId, UUID memberId) {
        if (!teamMemberRepository.existsByTeamIdAndMemberId(teamId, memberId)) {
            throw new ForbiddenException("해당 팀에 대한 접근 권한이 없습니다.");
        }
    }
}
