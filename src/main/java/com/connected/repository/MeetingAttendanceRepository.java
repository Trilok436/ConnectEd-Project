package com.connected.repository;

import com.connected.model.MeetingAttendanceEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MeetingAttendanceRepository extends JpaRepository<MeetingAttendanceEvent, Long> {
    List<MeetingAttendanceEvent> findByAppointmentIdOrderByEventTimestampAsc(Long appointmentId);
    List<MeetingAttendanceEvent> findByMeetSpaceNameOrderByEventTimestampAsc(String meetSpaceName);
    boolean existsByAppointmentIdAndConferenceRecordIdAndParticipantNameAndEventType(
            Long appointmentId, String conferenceRecordId, String participantName, String eventType);
}
