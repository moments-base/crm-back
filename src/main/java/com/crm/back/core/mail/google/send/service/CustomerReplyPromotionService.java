package com.crm.back.core.mail.google.send.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.team.Team;
import com.crm.back.data.repository.customer.CustomerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerReplyPromotionService {

    private final CustomerRepository customerRepository;

    @Transactional(readOnly = true)
    public Optional<Customer> findRegisteredCustomer(Team team, String senderEmail) {
        if (team == null || senderEmail == null || senderEmail.isBlank()) {
            return Optional.empty();
        }
        return customerRepository.findFirstByTeamIdAndEmailIgnoreCaseOrderByCreatedAtAsc(
                team.getId(),
                senderEmail.trim()
        );
    }

    @Transactional
    public void promote(Team team, String senderEmail, String senderName) {
        if (team == null || senderEmail == null || senderEmail.isBlank()) {
            return;
        }

        customerRepository
                .findFirstByTeamIdAndEmailIgnoreCaseOrderByCreatedAtAsc(
                        team.getId(),
                        senderEmail.trim()
                )
                .ifPresent(customer -> customer.promoteToPotential(senderName));
    }
}
