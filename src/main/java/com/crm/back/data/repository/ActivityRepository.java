package com.crm.back.data.repository;

import com.crm.back.data.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, String> {
    List<Activity> findByOrganizationIdOrderByOccurredAtDesc(String organizationId);
    List<Activity> findAllByOrderByOccurredAtDesc();
}
