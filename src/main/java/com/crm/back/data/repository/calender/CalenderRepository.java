package com.crm.back.data.repository.calender;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.crm.back.data.entity.calender.Calender;

@Repository
public interface CalenderRepository extends JpaRepository<Calender, UUID> {

    List<Calender> findByTeamIdOrderByTimeAsc(UUID teamId);

    Optional<Calender> findByIdAndTeamId(UUID id, UUID teamId);

    @Query("""
            SELECT c FROM Calender c
            WHERE c.team.id = :teamId
              AND c.time < :to
              AND (c.endTime IS NULL OR c.endTime >= :from)
            ORDER BY c.time ASC
            """)
    List<Calender> findOverlapping(
            @Param("teamId") UUID teamId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );
}
