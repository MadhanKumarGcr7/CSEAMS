package com.cseams.service;

import com.cseams.model.*;
import com.cseams.repository.PointsConfigRepository;
import com.cseams.repository.PointsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PointsServiceTest {

    @Mock private PointsRepository pointsRepository;
    @Mock private PointsConfigRepository pointsConfigRepository;
    @Mock private RankingService rankingService;
    @Mock private AuditService auditService;

    @InjectMocks
    private PointsService pointsService;

    private Student student;
    private Event event;
    private Participation participation;

    @BeforeEach
    void setUp() {
        student = new Student();
        student.setStudentId(1L);
        student.setFullName("Alice");

        event = new Event();
        event.setEventId(1L);
        event.setEventName("Test Event");

        participation = new Participation();
        participation.setParticipationId(1L);
        participation.setStudent(student);
        participation.setEvent(event);
        participation.setApprovalStatus(Participation.ApprovalStatus.Approved);
        participation.setAttendanceStatus(Participation.AttendanceStatus.Present);
        participation.setResultPosition(Participation.ResultPosition.Winner);
        participation.setEventLevel(Participation.EventLevel.College);
    }

    @Test
    void awardPoints_withApprovedPresentWinner_savesPointsRecord() {
        when(pointsConfigRepository.findByLevelAndPosition(any(), any())).thenReturn(Optional.empty());
        when(pointsRepository.findByParticipation_ParticipationId(1L)).thenReturn(Optional.empty());
        doNothing().when(auditService).log(any(), any(), any(), any());
        doNothing().when(rankingService).recalculateRankings();

        pointsService.awardPoints(participation);

        ArgumentCaptor<Points> captor = ArgumentCaptor.forClass(Points.class);
        verify(pointsRepository).save(captor.capture());
        assertThat(captor.getValue().getPointsAwarded()).isGreaterThan(0);
    }

    @Test
    void awardPoints_triggersRankingRecalculation() {
        when(pointsConfigRepository.findByLevelAndPosition(any(), any())).thenReturn(Optional.empty());
        when(pointsRepository.findByParticipation_ParticipationId(1L)).thenReturn(Optional.empty());
        doNothing().when(auditService).log(any(), any(), any(), any());
        doNothing().when(rankingService).recalculateRankings();

        pointsService.awardPoints(participation);

        verify(rankingService).recalculateRankings();
    }

    @Test
    void awardPoints_withPendingApproval_doesNotSavePoints() {
        participation.setApprovalStatus(Participation.ApprovalStatus.Pending);
        when(pointsRepository.findByParticipation_ParticipationId(1L)).thenReturn(Optional.empty());

        pointsService.awardPoints(participation);

        verify(pointsRepository, never()).save(any());
    }

    @Test
    void awardPoints_withAbsentStudent_doesNotSavePoints() {
        participation.setAttendanceStatus(Participation.AttendanceStatus.Absent);
        when(pointsRepository.findByParticipation_ParticipationId(1L)).thenReturn(Optional.empty());

        pointsService.awardPoints(participation);

        verify(pointsRepository, never()).save(any());
    }

    @Test
    void awardPoints_withNaResult_doesNotSavePoints() {
        participation.setResultPosition(Participation.ResultPosition.N_A);
        when(pointsRepository.findByParticipation_ParticipationId(1L)).thenReturn(Optional.empty());

        pointsService.awardPoints(participation);

        verify(pointsRepository, never()).save(any());
    }

    @Test
    void awardPoints_withPointsConfigPresent_usesConfiguredPoints() {
        PointsConfig config = new PointsConfig();
        config.setPointsValue(35);
        when(pointsConfigRepository.findByLevelAndPosition(any(), any())).thenReturn(Optional.of(config));
        when(pointsRepository.findByParticipation_ParticipationId(1L)).thenReturn(Optional.empty());
        doNothing().when(auditService).log(any(), any(), any(), any());
        doNothing().when(rankingService).recalculateRankings();

        pointsService.awardPoints(participation);

        ArgumentCaptor<Points> captor = ArgumentCaptor.forClass(Points.class);
        verify(pointsRepository).save(captor.capture());
        assertThat(captor.getValue().getPointsAwarded()).isEqualTo(35);
    }

    @Test
    void awardPoints_withNullParticipation_doesNothing() {
        pointsService.awardPoints(null);
        verifyNoInteractions(pointsRepository, rankingService);
    }
}
