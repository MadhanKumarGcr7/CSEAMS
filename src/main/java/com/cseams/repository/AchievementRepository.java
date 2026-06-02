package com.cseams.repository;

import com.cseams.model.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    List<Achievement> findByStudent_StudentId(Long studentId);
    List<Achievement> findByEvent_EventId(Long eventId);
    List<Achievement> findByStudent_StudentIdAndCertificatePathIsNotNull(Long studentId);
    java.util.Optional<Achievement> findByStudent_StudentIdAndEvent_EventId(Long studentId, Long eventId);
}
