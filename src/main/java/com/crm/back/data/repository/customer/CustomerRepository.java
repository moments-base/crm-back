package com.crm.back.data.repository.customer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.crm.back.data.entity.customer.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    List<Customer> findByTeamId(UUID teamId);

    Optional<Customer> findByIdAndTeamId(UUID id, UUID teamId);
}
