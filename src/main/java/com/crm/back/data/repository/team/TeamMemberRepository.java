package com.crm.back.data.repository.team;

import com.crm.back.data.entity.team.TeamMember;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TeamMemberRepository extends JpaRepository<TeamMember, UUID> {

    boolean existsByTeamIdAndMemberId(UUID teamId, UUID memberId);
    
    @EntityGraph(attributePaths = {"team", "member"})
    Optional<TeamMember> findByTeamIdAndMemberId(UUID teamId, UUID memberId);

    List<TeamMember> findByMemberId(UUID memberId);

}
