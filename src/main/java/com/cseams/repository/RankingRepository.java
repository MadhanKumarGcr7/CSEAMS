package com.cseams.repository;

import com.cseams.model.Ranking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RankingRepository extends JpaRepository<Ranking, Long> {

    Optional<Ranking> findByStudent_StudentId(Long studentId);

    /** Overall leaderboard: sorted by points desc, then events count desc, then name asc */
    @Query("SELECT r FROM Ranking r JOIN r.student s ORDER BY r.totalPoints DESC, r.eventsCount DESC, s.fullName ASC")
    List<Ranking> findAllOrderedOverall();

    /** Department leaderboard */
    @Query("SELECT r FROM Ranking r JOIN r.student s WHERE s.department.deptId = :deptId ORDER BY r.totalPoints DESC, r.eventsCount DESC, s.fullName ASC")
    List<Ranking> findByDeptOrdered(@Param("deptId") Long deptId);

    /** Year leaderboard */
    @Query("SELECT r FROM Ranking r JOIN r.student s WHERE s.yearOfStudy = :year ORDER BY r.totalPoints DESC, r.eventsCount DESC, s.fullName ASC")
    List<Ranking> findByYearOrdered(@Param("year") int year);

    /** All rankings by dept for rank recalculation */
    @Query("SELECT r FROM Ranking r JOIN r.student s WHERE s.department.deptId = :deptId")
    List<Ranking> findByDept(@Param("deptId") Long deptId);

    /** All rankings by year for rank recalculation */
    @Query("SELECT r FROM Ranking r JOIN r.student s WHERE s.yearOfStudy = :year")
    List<Ranking> findByYear(@Param("year") int year);
}
