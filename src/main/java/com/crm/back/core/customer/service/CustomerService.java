package com.crm.back.core.customer.service;

import java.util.List;
import java.util.UUID;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.core.customer.dto.CustomerRequest.CustomerCreateRequest;
import com.crm.back.core.customer.dto.CustomerRequest.CustomerUpdateRequest;
import com.crm.back.core.customer.dto.CustomerResponse.CustomerDetailResponse;
import com.crm.back.core.customer.dto.CustomerResponse.CustomerListResponse;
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
        public void createCustomer(CustomerCreateRequest request) {
                Team team = teamRepository.findById(request.teamId())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "팀을 찾을 수 없습니다. (ID: " + request.teamId() + ")"));

                Customer customer = Customer.builder()
                                .team(team)
                                .name(request.name())
                                .affiliation(request.affiliation())
                                .email(request.email())
                                .phoneNumber(request.phoneNumber())
                                .summary(request.summary())
                                .build();

                team.addCustomer(customer);
                customerRepository.save(customer);
        }

        public CustomerDetailResponse getCustomer(UUID teamId, UUID id) {
                Customer customer = customerRepository.findByIdAndTeamId(id, teamId)
                                .orElseThrow(() -> new EntityNotFoundException("고객을 찾을 수 없습니다. (ID: " + id + ")"));

                return CustomerDetailResponse.from(customer);
        }

        public List<CustomerListResponse> getCustomers(UUID teamId) {
                List<Customer> customers = customerRepository.findByTeamId(teamId);

                return customers.stream()
                                .map(CustomerListResponse::from)
                                .toList();
        }

        @Transactional
        public CustomerDetailResponse updateCustomer(UUID teamId, UUID id, CustomerUpdateRequest request) {
                Customer customer = customerRepository.findByIdAndTeamId(id, teamId)
                                .orElseThrow(() -> new EntityNotFoundException("고객을 찾을 수 없습니다. (ID: " + id + ")"));

                customer.update(
                                request.name(),
                                request.affiliation(),
                                request.email(),
                                request.phoneNumber(),
                                request.summary());
                return CustomerDetailResponse.from(customer);
        }

        @Transactional
        public void deleteCustomer(UUID teamId, UUID id) {
                Customer customer = customerRepository.findByIdAndTeamId(id, teamId)
                                .orElseThrow(() -> new EntityNotFoundException("고객을 찾을 수 없습니다. (ID: " + id + ")"));

                customerRepository.delete(customer);
        }
}
