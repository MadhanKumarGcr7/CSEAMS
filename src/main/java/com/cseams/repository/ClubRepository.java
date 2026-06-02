package com.cseams.repository;

import com.cseams.model.Club;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClubRepository extends JpaRepository<Club, Long> {
    List<Club> findByIsActiveTrue();
    List<Club> findByAdvisor_StaffId(Long staffId);
}
