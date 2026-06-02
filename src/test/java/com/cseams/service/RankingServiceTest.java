package com.cseams.service;

import com.cseams.model.Ranking;
import com.cseams.model.Student;
import com.cseams.repository.ParticipationRepository;
import com.cseams.repository.PointsRepository;
import com.cseams.repository.RankingRepository;
import com.cseams.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RankingServiceTest {

    @Mock private RankingRepository rankingRepository;
    @Mock private StudentRepository studentRepository;
    @Mock private PointsRepository pointsRepository;
    @Mock private ParticipationRepository participationRepository;

    @InjectMocks
    private RankingService rankingService;

    private Student alice, bob, charlie;

    @BeforeEach
    void setUp() {
        alice   = buildStudent(1L, "Alice",   300, 1);
        bob     = buildStudent(2L, "Bob",     250, 1);
        charlie = buildStudent(3L, "Charlie", 180, 2);

        when(studentRepository.findAll()).thenReturn(List.of(bob, charlie, alice));

        // Stub ranks – each student has an existing or new Ranking
        when(rankingRepository.findByStudent_StudentId(1L)).thenReturn(Optional.empty());
        when(rankingRepository.findByStudent_StudentId(2L)).thenReturn(Optional.empty());
        when(rankingRepository.findByStudent_StudentId(3L)).thenReturn(Optional.empty());

        // Stub points
        when(pointsRepository.sumPointsByStudent(1L)).thenReturn(300);
        when(pointsRepository.sumPointsByStudent(2L)).thenReturn(250);
        when(pointsRepository.sumPointsByStudent(3L)).thenReturn(180);

        // Stub events count
        when(participationRepository.countPresentByStudent(anyLong())).thenReturn(3L);

        // rankingRepository.save returns the passed object
        when(rankingRepository.save(any(Ranking.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void recalculateRankings_assignsOverallRanks() {
        rankingService.recalculateRankings();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Ranking>> captor = ArgumentCaptor.forClass(List.class);
        verify(rankingRepository).saveAll(captor.capture());

        List<Ranking> savedRankings = captor.getValue();
        assertThat(savedRankings).hasSize(3);

        // Alice has the most points, should be rank 1
        Ranking aliceRanking = savedRankings.stream()
                .filter(r -> r.getStudent().getStudentId().equals(1L))
                .findFirst().orElseThrow();
        assertThat(aliceRanking.getOverallRank()).isEqualTo(1);
    }

    @Test
    void recalculateRankings_bobShouldBeRank2() {
        rankingService.recalculateRankings();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Ranking>> captor = ArgumentCaptor.forClass(List.class);
        verify(rankingRepository).saveAll(captor.capture());

        Ranking bobRanking = captor.getValue().stream()
                .filter(r -> r.getStudent().getStudentId().equals(2L))
                .findFirst().orElseThrow();
        assertThat(bobRanking.getOverallRank()).isEqualTo(2);
    }

    @Test
    void recalculateRankings_setsCorrectTotalPoints() {
        rankingService.recalculateRankings();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Ranking>> captor = ArgumentCaptor.forClass(List.class);
        verify(rankingRepository).saveAll(captor.capture());

        Ranking aliceRanking = captor.getValue().stream()
                .filter(r -> r.getStudent().getStudentId().equals(1L))
                .findFirst().orElseThrow();
        assertThat(aliceRanking.getTotalPoints()).isEqualTo(300);
    }

    @Test
    void recalculateRankings_savesAllRankings() {
        rankingService.recalculateRankings();
        // saveAll should be called with all 3 student rankings
        verify(rankingRepository, times(1)).saveAll(argThat(list -> ((List<?>) list).size() == 3));
    }

    private Student buildStudent(Long id, String name, int points, int year) {
        Student s = new Student();
        s.setStudentId(id);
        s.setFullName(name);
        s.setYearOfStudy(year);
        return s;
    }
}
