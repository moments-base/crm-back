package com.crm.back.data.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.crm.back.data.entity.Member;
import com.crm.back.data.entity.Team;
import com.crm.back.data.entity.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, UUID> {

    List<TeamMember> findByMember(Member member);

    List<TeamMember> findByMemberId(UUID memberId);

    List<TeamMember> findByTeam(Team team);

    List<TeamMember> findByTeamId(UUID teamId);

    Optional<TeamMember> findFirstByMemberOrderByCreatedAtAsc(Member member);
}
