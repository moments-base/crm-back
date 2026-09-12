package com.crm.back.core.customer.service;

import java.util.List;
import java.util.UUID;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.core.customer.dto.CustomerRequest.CustomerCreateRequest;
import com.crm.back.core.customer.dto.CustomerRequest.CustomerUpdateRequest;
import com.crm.back.core.customer.dto.CustomerResponse;
import com.crm.back.data.entity.Customer;
import com.crm.back.data.entity.Team;
import com.crm.back.data.repository.CustomerRepository;
import com.crm.back.data.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final TeamRepository teamRepository;

    @Transactional
    public CustomerResponse createCustomer(CustomerCreateRequest request) {
        Team team = null;
        if (request.teamId() != null) {
            team = teamRepository.findById(request.teamId())
                    .orElseThrow(() -> new EntityNotFoundException("팀을 찾을 수 없습니다. (ID: " + request.teamId() + ")"));
        }

        Customer customer = Customer.builder()
                .team(team)
                .name(request.name())
                .companyName(request.companyName())
                .email(request.email())
                .phone(request.phone())
                .memo(request.memo())
                .build();

        Customer saved = customerRepository.save(customer);
        return CustomerResponse.from(saved);
    }

    public CustomerResponse getCustomer(UUID id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("고객을 찾을 수 없습니다. (ID: " + id + ")"));
        return CustomerResponse.from(customer);
    }

    public List<CustomerResponse> getCustomers(String companyName, UUID teamId) {
        List<Customer> customers;
        if (teamId != null) {
            if (companyName != null && !companyName.isBlank()) {
                customers = customerRepository.findByTeamIdAndCompanyName(teamId, companyName);
            } else {
                customers = customerRepository.findByTeamId(teamId);
            }
        } else if (companyName != null && !companyName.isBlank()) {
            customers = customerRepository.findByCompanyName(companyName);
        } else {
            customers = customerRepository.findAll();
        }
        return customers.stream()
                .map(CustomerResponse::from)
                .toList();
    }

    @Transactional
    public CustomerResponse updateCustomer(UUID id, CustomerUpdateRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("고객을 찾을 수 없습니다. (ID: " + id + ")"));

        Team team = customer.getTeam();
        if (request.teamId() != null) {
            team = teamRepository.findById(request.teamId())
                    .orElseThrow(() -> new EntityNotFoundException("팀을 찾을 수 없습니다. (ID: " + request.teamId() + ")"));
        }

        customer.update(
                request.name(),
                request.companyName(),
                request.email(),
                request.phone(),
                request.memo(),
                team
        );
        return CustomerResponse.from(customer);
    }

    @Transactional
    public void deleteCustomer(UUID id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("고객을 찾을 수 없습니다. (ID: " + id + ")"));
        customerRepository.delete(customer);
    }
}

