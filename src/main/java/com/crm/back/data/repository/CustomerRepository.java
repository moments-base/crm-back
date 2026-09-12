package com.crm.back.data.repository;

import java.util.List;
import java.util.UUID;

import com.crm.back.data.entity.Customer;
import com.crm.back.data.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    List<Customer> findByCompanyName(String companyName);

    List<Customer> findByTeam(Team team);

    List<Customer> findByTeamId(UUID teamId);

    List<Customer> findByTeamIdAndCompanyName(UUID teamId, String companyName);
}

