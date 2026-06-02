package com.cseams.repository;

import com.cseams.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    @Query("SELECT n FROM Notification n WHERE n.targetRole = 'All' " +
           "OR n.targetRole = :role " +
           "OR (n.targetRole = 'Student' AND n.targetDepartment.deptId = :deptId) " +
           "ORDER BY n.createdAt DESC")
    List<Notification> findNotificationsForUser(@Param("role") Notification.TargetRole role, @Param("deptId") Long deptId);

    @Query("SELECT n FROM Notification n WHERE n.targetRole = 'All' " +
           "OR n.targetRole = :role " +
           "ORDER BY n.createdAt DESC")
    List<Notification> findNotificationsForUserWithoutDept(@Param("role") Notification.TargetRole role);
}
