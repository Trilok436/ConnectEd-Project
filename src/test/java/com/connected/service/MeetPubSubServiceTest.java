package com.connected.service;

import com.connected.model.Appointment;
import com.connected.model.MeetingAttendanceEvent;
import com.connected.repository.AppUserRepository;
import com.connected.repository.AppointmentRepository;
import com.connected.repository.MeetingAttendanceRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class MeetPubSubServiceTest {

    @Test
    void parsesJoinLeaveAndCloudEventsSubjectAndLinksAppointment() {
        MeetingAttendanceRepository attendanceRepo = Mockito.mock(MeetingAttendanceRepository.class);
        AppointmentRepository appointmentRepo = Mockito.mock(AppointmentRepository.class);
        AppUserRepository userRepo = Mockito.mock(AppUserRepository.class);
        GoogleAuthService googleAuthService = Mockito.mock(GoogleAuthService.class);

        Appointment appt = new Appointment();
        appt.setId(7L);
        appt.setMeetSpaceName("spaces/abc-defg-hij");

        when(appointmentRepo.findByMeetSpaceName("spaces/abc-defg-hij")).thenReturn(Optional.of(appt));
        when(attendanceRepo.save(any(MeetingAttendanceEvent.class))).thenAnswer(inv -> inv.getArgument(0));

        MeetPubSubService service = new MeetPubSubService(
                attendanceRepo, appointmentRepo, userRepo, googleAuthService,
                new WorkspaceEventsService(new ObjectMapper(), "connected-503719", "Connected"),
                new ObjectMapper(), false, "connected-503719", "Connect"
        );

        String joinPayload = "{\"participantSession\":{\"name\":\"conferenceRecords/rec-1/participants/p-1/participantSessions/s-1\"}}";
        MeetingAttendanceEvent joined = service.processMeetEventPayload(
                joinPayload,
                "google.workspace.meet.participant.v2.joined",
                "//meet.googleapis.com/spaces/abc-defg-hij"
        );
        assertEquals("JOINED", joined.getEventType());
        assertEquals(7L, joined.getAppointmentId());
        assertEquals("spaces/abc-defg-hij", joined.getMeetSpaceName());
        assertEquals("conferenceRecords/rec-1", joined.getConferenceRecordId());

        String leavePayload = "{\"space\":\"spaces/abc-defg-hij\",\"participantEmail\":\"s@example.com\"}";
        MeetingAttendanceEvent left = service.processMeetEventPayload(leavePayload, "google.workspace.meet.participant.v2.left", "");
        assertEquals("LEFT", left.getEventType());
        assertEquals(7L, left.getAppointmentId());
    }

    @Test
    void normalizesShortAndFullSubscriptionNames() {
        MeetPubSubService shortSub = new MeetPubSubService(
                Mockito.mock(MeetingAttendanceRepository.class),
                Mockito.mock(AppointmentRepository.class),
                Mockito.mock(AppUserRepository.class),
                Mockito.mock(GoogleAuthService.class),
                Mockito.mock(WorkspaceEventsService.class),
                new ObjectMapper(),
                false,
                "connected-503719",
                "Connect"
        );
        assertEquals("projects/connected-503719/subscriptions/Connect", shortSub.resolveSubscriptionName().toString());

        MeetPubSubService fullSub = new MeetPubSubService(
                Mockito.mock(MeetingAttendanceRepository.class),
                Mockito.mock(AppointmentRepository.class),
                Mockito.mock(AppUserRepository.class),
                Mockito.mock(GoogleAuthService.class),
                Mockito.mock(WorkspaceEventsService.class),
                new ObjectMapper(),
                false,
                "connected-503719",
                "projects/connected-503719/subscriptions/Connect"
        );
        assertEquals("projects/connected-503719/subscriptions/Connect", fullSub.resolveSubscriptionName().toString());
    }
}
