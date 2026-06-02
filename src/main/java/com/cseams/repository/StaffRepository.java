package com.cseams.repository;

import com.cseams.model.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StaffRepository extends JpaRepository<Staff, Long> {
    Optional<Staff> findByUser_UserId(Long userId);
    List<Staff> findByDepartment_DeptId(Long deptId);
    Optional<Staff> findByEmail(String email);
}
