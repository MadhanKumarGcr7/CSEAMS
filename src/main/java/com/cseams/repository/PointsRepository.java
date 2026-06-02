package com.cseams.repository;

import com.cseams.model.Points;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PointsRepository extends JpaRepository<Points, Long> {

    List<Points> findByStudent_StudentId(Long studentId);

    Optional<Points> findByParticipation_ParticipationId(Long participationId);

    boolean existsByParticipation_ParticipationId(Long participationId);

    @Query("SELECT COALESCE(SUM(p.pointsAwarded), 0) FROM Points p WHERE p.student.studentId = :studentId")
    int sumPointsByStudent(@Param("studentId") Long studentId);

    @Query("SELECT COUNT(p) FROM Points p WHERE p.event.eventId = :eventId")
    long countByEvent(@Param("eventId") Long eventId);
}
