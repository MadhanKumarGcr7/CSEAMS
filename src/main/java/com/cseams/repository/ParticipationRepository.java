package com.cseams.repository;

import com.cseams.model.Participation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipationRepository extends JpaRepository<Participation, Long> {

    List<Participation> findByEvent_EventId(Long eventId);

    List<Participation> findByStudent_StudentId(Long studentId);

    Optional<Participation> findByEvent_EventIdAndStudent_StudentId(Long eventId, Long studentId);

    boolean existsByEvent_EventIdAndStudent_StudentId(Long eventId, Long studentId);

    List<Participation> findByEvent_EventIdAndApprovalStatus(Long eventId, Participation.ApprovalStatus status);

    @Query("SELECT COUNT(p) FROM Participation p WHERE p.event.eventId = :eventId AND p.approvalStatus = 'Approved'")
    long countApprovedByEvent(@Param("eventId") Long eventId);

    @Query("SELECT COUNT(p) FROM Participation p WHERE p.student.studentId = :studentId AND p.approvalStatus = 'Approved' AND p.attendanceStatus = 'Present'")
    long countPresentByStudent(@Param("studentId") Long studentId);

    @Query("SELECT p FROM Participation p JOIN p.event e JOIN e.coordinators c WHERE c.staffId = :staffId AND p.approvalStatus = 'Pending'")
    List<Participation> findPendingByStaff(@Param("staffId") Long staffId);

    @Query("SELECT COUNT(p) FROM Participation p WHERE p.student.studentId = :studentId AND p.approvalStatus = 'Approved'")
    long countApprovedByStudent(@Param("studentId") Long studentId);
}
