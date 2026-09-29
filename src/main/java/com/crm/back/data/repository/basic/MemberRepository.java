package com.crm.back.data.repository.basic;

import java.util.Optional;
import java.util.UUID;

import com.crm.back.data.entity.basic.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, UUID> {

    Optional<Member> findByEmail(String email);

    Optional<Member> findByProviderAndProviderId(String provider, String providerId);
}
