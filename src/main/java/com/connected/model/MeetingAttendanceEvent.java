package com.connected.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "meeting_attendance_events")
public class MeetingAttendanceEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long appointmentId;
    private String meetSpaceName;
    private String conferenceRecordId;
    private String participantSessionName;
    private String participantEmail;
    private String participantName;
    private String userType;
    private String joinTime;
    private String leaveTime;

    @Column(nullable = false)
    private String eventType; // JOINED, LEFT, ENDED, SYNCED

    @Column(nullable = false)
    private Instant eventTimestamp = Instant.now();

    @Column(columnDefinition = "TEXT")
    private String rawPayload;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }

    public String getMeetSpaceName() { return meetSpaceName; }
    public void setMeetSpaceName(String meetSpaceName) { this.meetSpaceName = meetSpaceName; }

    public String getConferenceRecordId() { return conferenceRecordId; }
    public void setConferenceRecordId(String conferenceRecordId) { this.conferenceRecordId = conferenceRecordId; }

    public String getParticipantSessionName() { return participantSessionName; }
    public void setParticipantSessionName(String participantSessionName) { this.participantSessionName = participantSessionName; }

    public String getParticipantEmail() { return participantEmail; }
    public void setParticipantEmail(String participantEmail) { this.participantEmail = participantEmail; }

    public String getParticipantName() { return participantName; }
    public void setParticipantName(String participantName) { this.participantName = participantName; }

    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }

    public String getJoinTime() { return joinTime; }
    public void setJoinTime(String joinTime) { this.joinTime = joinTime; }

    public String getLeaveTime() { return leaveTime; }
    public void setLeaveTime(String leaveTime) { this.leaveTime = leaveTime; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public Instant getEventTimestamp() { return eventTimestamp; }
    public void setEventTimestamp(Instant eventTimestamp) { this.eventTimestamp = eventTimestamp; }

    public String getRawPayload() { return rawPayload; }
    public void setRawPayload(String rawPayload) { this.rawPayload = rawPayload; }
}
