package com.crm.back.core.customer.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.core.customer.controller.dto.CustomerRequest.CustomerCreateRequest;
import com.crm.back.core.customer.controller.dto.CustomerRequest.CustomerFunnelUpdateRequest;
import com.crm.back.core.customer.controller.dto.CustomerRequest.CustomerUpdateRequest;
import com.crm.back.core.customer.controller.dto.CustomerResponse.CustomerDetailResponse;
import com.crm.back.core.customer.controller.dto.CustomerResponse.CustomerFunnelResponse;
import com.crm.back.core.customer.controller.dto.CustomerResponse.CustomerListResponse;
import com.crm.back.core.customer.event.CustomerSummaryEventPublisher;
import com.crm.back.data.entity.team.Team;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customer.CustomerFunnelStatus;
import com.crm.back.data.repository.team.TeamMemberRepository;
import com.crm.back.data.repository.team.TeamRepository;
import com.crm.back.data.repository.customer.CustomerRepository;
import com.crm.back.secret.dto.AuthMemberData;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TeamRepository teamRepository;
    private final CustomerSummaryEventPublisher customerSummaryEventPublisher;

    @Transactional
    public void createCustomer(
        UUID teamId,
        CustomerCreateRequest dto,
        AuthMemberData authMemberData
    ) {
        validateTeamMembership(teamId, authMemberData.id());

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "팀을 찾을 수 없습니다. (ID: " + teamId + ")"));

        Customer customer = Customer.builder()
                .team(team)
                .name(dto.name())
                .affiliation(dto.affiliation())
                .email(dto.email())
                .phoneNumber(dto.phoneNumber())
                .summary(dto.summary())
                .funnelStatus(dto.funnelStatus() == null
                        ? CustomerFunnelStatus.POTENTIAL
                        : dto.funnelStatus())
                .build();

        team.addCustomer(customer);
        customerRepository.save(customer);
    }

    @Transactional(readOnly = true)
    public CustomerDetailResponse getCustomer(
        UUID teamId,
        UUID customerId,
        AuthMemberData authMemberData
    ) {
        Customer customer = findCustomer(teamId, customerId, authMemberData);
        return CustomerDetailResponse.from(customer);
    }

    @Transactional(readOnly = true)
    public CustomerFunnelResponse getCustomerFunnel(
        UUID teamId,
        UUID customerId,
        AuthMemberData authMemberData
    ) {
        Customer customer = findCustomer(teamId, customerId, authMemberData);
        return CustomerFunnelResponse.from(customer);
    }

    @Transactional(readOnly = true)
    public List<CustomerListResponse> getCustomers(
        UUID teamId,
        CustomerFunnelStatus funnelStatus,
        AuthMemberData authMemberData
    ) {
        validateTeamMembership(teamId, authMemberData.id());

        List<Customer> customers = findCustomers(teamId, funnelStatus);
        return customers.stream()
                .map(CustomerListResponse::from)
                .toList();
    }

    @Transactional
    public CustomerDetailResponse updateCustomer(
        UUID teamId,
        UUID customerId,
        CustomerUpdateRequest dto,
        AuthMemberData authMemberData
    ) {
        Customer customer = findCustomer(teamId, customerId, authMemberData);

        customer.update(
                dto.name(),
                dto.affiliation(),
                dto.email(),
                dto.phoneNumber(),
                dto.summary(),
                dto.funnelStatus());
        customerSummaryEventPublisher.publish(customer.getId());
        return CustomerDetailResponse.from(customer);
    }

    @Transactional
    public CustomerFunnelResponse updateCustomerFunnel(
        UUID teamId,
        UUID customerId,
        CustomerFunnelUpdateRequest dto,
        AuthMemberData authMemberData
    ) {
        Customer customer = findCustomer(teamId, customerId, authMemberData);
        customer.updateFunnelStatus(dto.funnelStatus());
        customerSummaryEventPublisher.publish(customer.getId());
        return CustomerFunnelResponse.from(customer);
    }

    @Transactional
    public void deleteCustomer(
        UUID teamId,
        UUID customerId,
        AuthMemberData authMemberData
    ) {
        Customer customer = findCustomer(teamId, customerId, authMemberData);
        customerRepository.delete(customer);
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

    private List<Customer> findCustomers(
            UUID teamId,
            CustomerFunnelStatus funnelStatus
    ) {
        if (funnelStatus != null) {
            return customerRepository.findByTeamIdAndFunnelStatus(teamId, funnelStatus);
        }
        return customerRepository.findByTeamId(teamId);
    }
}
