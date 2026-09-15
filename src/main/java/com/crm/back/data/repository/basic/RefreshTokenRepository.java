package com.crm.back.data.repository.basic;

import java.util.Optional;
import java.util.UUID;

import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.basic.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByToken(String token);

    Optional<RefreshToken> findByMember(Member member);

    void deleteByMember(Member member);
}
