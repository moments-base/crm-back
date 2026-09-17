package com.crm.back.core.customerFunnel.service;

import java.util.List;
import java.util.UUID;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.core.customerFunnel.dto.CustomerFunnelRequest.Create;
import com.crm.back.core.customerFunnel.dto.CustomerFunnelRequest.Update;
import com.crm.back.core.customerFunnel.dto.CustomerFunnelResponse;
import com.crm.back.data.entity.basic.Team;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customerFunnel.CustomerFunnel;
import com.crm.back.data.entity.customerFunnel.CustomerFunnelStatus;
import com.crm.back.data.repository.basic.TeamRepository;
import com.crm.back.data.repository.customer.CustomerRepository;
import com.crm.back.data.repository.customerFunnel.CustomerFunnelRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerFunnelService {

    private final CustomerFunnelRepository customerFunnelRepository;
    private final TeamRepository teamRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public CustomerFunnelResponse create(UUID teamId, Create request) {
        Team team = findTeam(teamId);
        Customer customer = findCustomer(teamId, request.customerId());

        CustomerFunnel funnel = CustomerFunnel.builder()
                .team(team)
                .customer(customer)
                .title(request.title())
                .targetDate(request.targetDate())
                .priority(request.priority())
                .status(request.status())
                .summary(request.summary())
                .build();

        return CustomerFunnelResponse.from(customerFunnelRepository.save(funnel));
    }

    public List<CustomerFunnelResponse> getAll(UUID teamId, CustomerFunnelStatus status) {
        findTeam(teamId);

        List<CustomerFunnel> funnels = status == null
                ? customerFunnelRepository.findByTeamIdOrderByCreatedAtDesc(teamId)
                : customerFunnelRepository.findByTeamIdAndStatusOrderByCreatedAtDesc(teamId, status);

        return funnels.stream()
                .map(CustomerFunnelResponse::from)
                .toList();
    }

    public CustomerFunnelResponse get(UUID teamId, UUID funnelId) {
        return CustomerFunnelResponse.from(findCustomerFunnel(teamId, funnelId));
    }

    @Transactional
    public CustomerFunnelResponse update(UUID teamId, UUID funnelId, Update request) {
        CustomerFunnel funnel = findCustomerFunnel(teamId, funnelId);
        Customer customer = findCustomer(teamId, request.customerId());

        funnel.update(
                request.title(),
                customer,
                request.targetDate(),
                request.priority(),
                request.summary()
        );
        funnel.changeStatus(request.status());

        return CustomerFunnelResponse.from(funnel);
    }

    @Transactional
    public void delete(UUID teamId, UUID funnelId) {
        customerFunnelRepository.delete(findCustomerFunnel(teamId, funnelId));
    }

    private Team findTeam(UUID teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "팀을 찾을 수 없습니다. (ID: " + teamId + ")"));
    }

    private Customer findCustomer(UUID teamId, UUID customerId) {
        return customerRepository.findByIdAndTeamId(customerId, teamId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "고객을 찾을 수 없습니다. (ID: " + customerId + ")"));
    }

    private CustomerFunnel findCustomerFunnel(UUID teamId, UUID funnelId) {
        return customerFunnelRepository.findByIdAndTeamId(funnelId, teamId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "고객 퍼널을 찾을 수 없습니다. (ID: " + funnelId + ")"));
    }
}
