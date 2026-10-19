package com.crm.back.core.customerFunnel.service;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.core.customer.event.CustomerSummaryEventPublisher;
import com.crm.back.core.customerFunnel.controller.dto.CustomerFunnelRequest.Create;
import com.crm.back.core.customerFunnel.controller.dto.CustomerFunnelRequest.Update;
import com.crm.back.core.customerFunnel.controller.dto.CustomerFunnelResponse;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customerFunnel.CustomerFunnel;
import com.crm.back.data.entity.customerFunnel.CustomerFunnelStatus;
import com.crm.back.data.entity.team.Team;
import com.crm.back.data.repository.customer.CustomerRepository;
import com.crm.back.data.repository.customerFunnel.CustomerFunnelRepository;
import com.crm.back.data.repository.team.TeamMemberRepository;
import com.crm.back.data.repository.team.TeamRepository;
import com.crm.back.secret.dto.AuthMemberData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerFunnelService {

    private final CustomerFunnelRepository customerFunnelRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TeamRepository teamRepository;
    private final CustomerRepository customerRepository;
    private final CustomerSummaryEventPublisher customerSummaryEventPublisher;

    @Transactional
    public CustomerFunnelResponse create(
        UUID teamId,
        Create request,
        AuthMemberData authMemberData
    ) {
        validateTeamMembership(teamId, authMemberData.id());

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

        CustomerFunnel savedFunnel = customerFunnelRepository.save(funnel);
        customerSummaryEventPublisher.publish(customer.getId());
        return CustomerFunnelResponse.from(savedFunnel);
    }

    @Transactional(readOnly = true)
    public List<CustomerFunnelResponse> getAll(
        UUID teamId,
        CustomerFunnelStatus status,
        AuthMemberData authMemberData
    ) {
        validateTeamMembership(teamId, authMemberData.id());
        findTeam(teamId);

        List<CustomerFunnel> funnels = status == null
                ? customerFunnelRepository.findByTeamIdOrderByCreatedAtDesc(teamId)
                : customerFunnelRepository.findByTeamIdAndStatusOrderByCreatedAtDesc(teamId, status);

        return funnels.stream()
                .map(CustomerFunnelResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerFunnelResponse get(
        UUID teamId,
        UUID funnelId,
        AuthMemberData authMemberData
    ) {
        return CustomerFunnelResponse.from(findCustomerFunnel(teamId, funnelId, authMemberData));
    }

    @Transactional
    public CustomerFunnelResponse update(
        UUID teamId,
        UUID funnelId,
        Update request,
        AuthMemberData authMemberData
    ) {
        CustomerFunnel funnel = findCustomerFunnel(teamId, funnelId, authMemberData);
        UUID previousCustomerId = funnel.getCustomer().getId();
        Customer customer = findCustomer(teamId, request.customerId());

        funnel.update(
                request.title(),
                customer,
                request.targetDate(),
                request.priority(),
                request.summary()
        );
        funnel.changeStatus(request.status());

        customerSummaryEventPublisher.publish(previousCustomerId, customer.getId());
        return CustomerFunnelResponse.from(funnel);
    }

    @Transactional
    public void delete(
        UUID teamId,
        UUID funnelId,
        AuthMemberData authMemberData
    ) {
        CustomerFunnel funnel = findCustomerFunnel(teamId, funnelId, authMemberData);
        UUID customerId = funnel.getCustomer().getId();
        customerFunnelRepository.delete(funnel);
        customerSummaryEventPublisher.publish(customerId);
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

    private CustomerFunnel findCustomerFunnel(
        UUID teamId,
        UUID funnelId,
        AuthMemberData authMemberData
    ) {
        validateTeamMembership(teamId, authMemberData.id());

        return customerFunnelRepository.findByIdAndTeamId(funnelId, teamId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "고객 퍼널을 찾을 수 없습니다. (ID: " + funnelId + ")"));
    }

    private void validateTeamMembership(UUID teamId, UUID memberId) {
        if (!teamMemberRepository.existsByTeamIdAndMemberId(teamId, memberId)) {
            throw new ForbiddenException("해당 팀에 대한 접근 권한이 없습니다.");
        }
    }
}
