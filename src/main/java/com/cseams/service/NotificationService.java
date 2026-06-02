package com.cseams.service;

import com.cseams.model.Department;
import com.cseams.model.Notification;
import com.cseams.model.Student;
import com.cseams.model.Staff;
import com.cseams.model.User;
import com.cseams.repository.NotificationRepository;
import com.cseams.repository.StudentRepository;
import com.cseams.repository.StaffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private StaffRepository staffRepository;

    public Notification createNotification(String title, String message, Notification.TargetRole targetRole, Department targetDept, User creator) {
        Notification notification = Notification.builder()
                .title(title)
                .message(message)
                .targetRole(targetRole)
                .targetDepartment(targetDept)
                .createdBy(creator)
                .isRead(false)
                .build();
        return notificationRepository.save(notification);
    }

    public List<Notification> getNotificationsForUser(User user) {
        if (user == null) {
            return List.of();
        }

        Notification.TargetRole targetRole = Notification.TargetRole.All;
        if (user.getRole() == User.Role.Admin) {
            targetRole = Notification.TargetRole.Admin;
            return notificationRepository.findNotificationsForUserWithoutDept(targetRole);
        } else if (user.getRole() == User.Role.Staff) {
            targetRole = Notification.TargetRole.Staff;
            Staff staff = staffRepository.findByUser_UserId(user.getUserId()).orElse(null);
            if (staff != null && staff.getDepartment() != null) {
                return notificationRepository.findNotificationsForUser(targetRole, staff.getDepartment().getDeptId());
            } else {
                return notificationRepository.findNotificationsForUserWithoutDept(targetRole);
            }
        } else if (user.getRole() == User.Role.Student) {
            targetRole = Notification.TargetRole.Student;
            Student student = studentRepository.findByUser_UserId(user.getUserId()).orElse(null);
            if (student != null && student.getDepartment() != null) {
                return notificationRepository.findNotificationsForUser(targetRole, student.getDepartment().getDeptId());
            } else {
                return notificationRepository.findNotificationsForUserWithoutDept(targetRole);
            }
        }

        return notificationRepository.findNotificationsForUserWithoutDept(Notification.TargetRole.All);
    }
}
