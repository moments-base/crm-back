package com.crm.back.data.repository.basic;

import com.crm.back.data.entity.basic.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MemberRepository extends JpaRepository<Member, UUID> {

    Optional<Member> findByProviderAndProviderId(String provider, String providerId);
}
