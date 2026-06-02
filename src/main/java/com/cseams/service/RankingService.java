package com.cseams.service;

import com.cseams.model.Ranking;
import com.cseams.model.Student;
import com.cseams.repository.RankingRepository;
import com.cseams.repository.StudentRepository;
import com.cseams.repository.PointsRepository;
import com.cseams.repository.ParticipationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class RankingService {

    @Autowired
    private RankingRepository rankingRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PointsRepository pointsRepository;

    @Autowired
    private ParticipationRepository participationRepository;

    public void recalculateRankings() {
        List<Student> students = studentRepository.findAll();
        List<Ranking> allRankings = new ArrayList<>();

        for (Student student : students) {
            Ranking ranking = rankingRepository.findByStudent_StudentId(student.getStudentId())
                    .orElseGet(() -> Ranking.builder().student(student).build());

            int totalPoints = pointsRepository.sumPointsByStudent(student.getStudentId());
            int eventsCount = (int) participationRepository.countPresentByStudent(student.getStudentId());

            ranking.setTotalPoints(totalPoints);
            ranking.setEventsCount(eventsCount);
            
            allRankings.add(rankingRepository.save(ranking));
        }

        // Sort comparator: 1) Points desc, 2) Events count desc, 3) Full name asc
        Comparator<Ranking> rankingComparator = (r1, r2) -> {
            if (r1.getTotalPoints() != r2.getTotalPoints()) {
                return Integer.compare(r2.getTotalPoints(), r1.getTotalPoints());
            }
            if (r1.getEventsCount() != r2.getEventsCount()) {
                return Integer.compare(r2.getEventsCount(), r1.getEventsCount());
            }
            String name1 = r1.getStudent().getFullName();
            String name2 = r2.getStudent().getFullName();
            return name1.compareToIgnoreCase(name2);
        };

        // 1. Overall Ranks
        allRankings.sort(rankingComparator);
        for (int i = 0; i < allRankings.size(); i++) {
            allRankings.get(i).setOverallRank(i + 1);
        }

        // 2. Department Ranks
        Map<Long, List<Ranking>> byDept = allRankings.stream()
                .filter(r -> r.getStudent().getDepartment() != null)
                .collect(Collectors.groupingBy(r -> r.getStudent().getDepartment().getDeptId()));

        for (Map.Entry<Long, List<Ranking>> entry : byDept.entrySet()) {
            List<Ranking> deptList = entry.getValue();
            deptList.sort(rankingComparator);
            for (int i = 0; i < deptList.size(); i++) {
                deptList.get(i).setDeptRank(i + 1);
            }
        }

        // 3. Year of Study Ranks
        Map<Integer, List<Ranking>> byYear = allRankings.stream()
                .collect(Collectors.groupingBy(r -> (int) r.getStudent().getYearOfStudy()));

        for (Map.Entry<Integer, List<Ranking>> entry : byYear.entrySet()) {
            List<Ranking> yearList = entry.getValue();
            yearList.sort(rankingComparator);
            for (int i = 0; i < yearList.size(); i++) {
                yearList.get(i).setYearRank(i + 1);
            }
        }

        rankingRepository.saveAll(allRankings);
    }

    public List<Ranking> getOverallLeaderboard() {
        return rankingRepository.findAllOrderedOverall();
    }

    public List<Ranking> getDeptLeaderboard(Long deptId) {
        return rankingRepository.findByDeptOrdered(deptId);
    }

    public List<Ranking> getYearLeaderboard(int year) {
        return rankingRepository.findByYearOrdered(year);
    }
}
