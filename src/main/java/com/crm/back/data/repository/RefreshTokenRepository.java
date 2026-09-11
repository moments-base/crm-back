package com.crm.back.data.repository;

import java.util.Optional;
import java.util.UUID;

import com.crm.back.data.entity.Member;
import com.crm.back.data.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByToken(String token);

    Optional<RefreshToken> findByMember(Member member);

    void deleteByMember(Member member);
}
