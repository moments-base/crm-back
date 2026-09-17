package com.crm.back.core.sale.service;

import java.util.List;
import java.util.UUID;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.core.sale.dto.SaleRequest.Create;
import com.crm.back.core.sale.dto.SaleRequest.Update;
import com.crm.back.core.sale.dto.SaleResponse;
import com.crm.back.data.entity.basic.Team;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customer.Sale;
import com.crm.back.data.entity.customer.SaleStatus;
import com.crm.back.data.repository.basic.TeamRepository;
import com.crm.back.data.repository.customer.CustomerRepository;
import com.crm.back.data.repository.customer.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SaleService {

    private final SaleRepository saleRepository;
    private final TeamRepository teamRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public SaleResponse create(UUID teamId, Create request) {
        Team team = findTeam(teamId);
        Customer customer = findCustomer(teamId, request.customerId());

        Sale sale = Sale.builder()
                .team(team)
                .customer(customer)
                .title(request.title())
                .amount(request.amount())
                .currency(request.currency())
                .deadline(request.deadline())
                .priority(request.priority())
                .status(request.status())
                .summary(request.summary())
                .build();

        return SaleResponse.from(saleRepository.save(sale));
    }

    public List<SaleResponse> getAll(UUID teamId, SaleStatus status) {
        findTeam(teamId);

        List<Sale> sales = status == null
                ? saleRepository.findByTeamIdOrderByCreatedAtDesc(teamId)
                : saleRepository.findByTeamIdAndStatusOrderByCreatedAtDesc(teamId, status);

        return sales.stream()
                .map(SaleResponse::from)
                .toList();
    }

    public SaleResponse get(UUID teamId, UUID saleId) {
        return SaleResponse.from(findSale(teamId, saleId));
    }

    @Transactional
    public SaleResponse update(UUID teamId, UUID saleId, Update request) {
        Sale sale = findSale(teamId, saleId);
        Customer customer = findCustomer(teamId, request.customerId());

        sale.update(
                request.title(),
                customer,
                request.amount(),
                request.currency(),
                request.deadline(),
                request.priority(),
                request.summary()
        );
        sale.changeStatus(request.status());

        return SaleResponse.from(sale);
    }

    @Transactional
    public void delete(UUID teamId, UUID saleId) {
        saleRepository.delete(findSale(teamId, saleId));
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

    private Sale findSale(UUID teamId, UUID saleId) {
        return saleRepository.findByIdAndTeamId(saleId, teamId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "영업 기회를 찾을 수 없습니다. (ID: " + saleId + ")"));
    }
}
