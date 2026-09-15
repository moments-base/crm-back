package com.crm.back.core.customer.service;

import java.util.List;
import java.util.UUID;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.core.customer.dto.CustomerMemoRequest.Create;
import com.crm.back.core.customer.dto.CustomerMemoRequest.Update;
import com.crm.back.core.customer.dto.CustomerMemoResponse;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customer.CustomerMemo;
import com.crm.back.data.repository.customer.CustomerMemoRepository;
import com.crm.back.data.repository.customer.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerMemoService {

    private final CustomerRepository customerRepository;
    private final CustomerMemoRepository customerMemoRepository;

    @Transactional
    public CustomerMemoResponse create(UUID teamId, UUID customerId, Create request) {
        Customer customer = findCustomer(teamId, customerId);
        CustomerMemo memo = CustomerMemo.builder()
                .content(request.content())
                .build();

        customer.addMemo(memo);
        return CustomerMemoResponse.from(customerMemoRepository.save(memo));
    }

    public List<CustomerMemoResponse> getAll(UUID teamId, UUID customerId) {
        findCustomer(teamId, customerId);

        return customerMemoRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(CustomerMemoResponse::from)
                .toList();
    }

    @Transactional
    public CustomerMemoResponse update(UUID teamId, UUID customerId, UUID memoId, Update request) {
        findCustomer(teamId, customerId);
        CustomerMemo memo = findMemo(customerId, memoId);
        memo.updateContent(request.content());
        return CustomerMemoResponse.from(memo);
    }

    @Transactional
    public void delete(UUID teamId, UUID customerId, UUID memoId) {
        Customer customer = findCustomer(teamId, customerId);
        CustomerMemo memo = findMemo(customerId, memoId);
        customer.removeMemo(memo);
    }

    private Customer findCustomer(UUID teamId, UUID customerId) {
        return customerRepository.findByIdAndTeamId(customerId, teamId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "고객을 찾을 수 없습니다. (ID: " + customerId + ")"));
    }

    private CustomerMemo findMemo(UUID customerId, UUID memoId) {
        return customerMemoRepository.findByIdAndCustomerId(memoId, customerId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "고객 메모를 찾을 수 없습니다. (ID: " + memoId + ")"));
    }
}
