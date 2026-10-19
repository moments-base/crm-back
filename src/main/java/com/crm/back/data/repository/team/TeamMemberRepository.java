package com.crm.back.data.repository.team;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.team.Team;
import com.crm.back.data.entity.team.TeamMember;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamMemberRepository extends JpaRepository<TeamMember, UUID> {

    boolean existsByTeamIdAndMemberId(UUID teamId, UUID memberId);
    
    @EntityGraph(attributePaths = {"team", "member"})
    Optional<TeamMember> findByTeamIdAndMemberId(UUID teamId, UUID memberId);

    List<TeamMember> findByMember(Member member);

    List<TeamMember> findByMemberId(UUID memberId);

    List<TeamMember> findByTeam(Team team);

    List<TeamMember> findByTeamId(UUID teamId);

    Optional<TeamMember> findFirstByMemberOrderByCreatedAtAsc(Member member);
}
