package com.cseams.repository;

import com.cseams.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByStatus(Event.EventStatus status);

    List<Event> findByStatusOrderByEventDateAsc(Event.EventStatus status);

    List<Event> findByCategory(Event.Category category);

    List<Event> findByDepartment_DeptId(Long deptId);

    @Query("SELECT DISTINCT e FROM Event e JOIN e.coordinators c WHERE c.staffId = :staffId ORDER BY e.eventDate DESC")
    List<Event> findByCoordinatorStaffId(@Param("staffId") Long staffId);

    @Query("SELECT DISTINCT e FROM Event e JOIN e.coordinators c WHERE c.staffId = :staffId AND e.status = :status ORDER BY e.eventDate ASC")
    List<Event> findByCoordinatorAndStatus(@Param("staffId") Long staffId, @Param("status") Event.EventStatus status);

    @Query("SELECT e FROM Event e WHERE e.status = 'Upcoming' AND e.eventDate <= :today")
    List<Event> findEventsToMarkOngoing(@Param("today") LocalDate today);

    @Query("SELECT e FROM Event e WHERE e.status = 'Ongoing' AND e.eventDate < :today")
    List<Event> findEventsToMarkCompleted(@Param("today") LocalDate today);

    @Query("SELECT COUNT(e) FROM Event e WHERE e.status = :status")
    long countByStatus(@Param("status") Event.EventStatus status);

    @Query("SELECT COUNT(e) FROM Event e WHERE e.category = :category")
    long countByCategory(@Param("category") Event.Category category);
}
