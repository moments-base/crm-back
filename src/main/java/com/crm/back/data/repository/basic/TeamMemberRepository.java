package com.crm.back.data.repository.basic;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.basic.Team;
import com.crm.back.data.entity.basic.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, UUID> {

    boolean existsByTeamIdAndMemberId(UUID teamId, UUID memberId);

    List<TeamMember> findByMember(Member member);

    List<TeamMember> findByMemberId(UUID memberId);

    List<TeamMember> findByTeam(Team team);

    List<TeamMember> findByTeamId(UUID teamId);

    Optional<TeamMember> findFirstByMemberOrderByCreatedAtAsc(Member member);
}
