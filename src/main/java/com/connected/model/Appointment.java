package com.connected.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String topic;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private String studentEmail;

    @Column(nullable = false)
    private String teacherEmail;

    private String organizerEmail;

    private Instant preferredDate;
    private Instant scheduledDate;
    private Instant endDate;

    @Column(nullable = false)
    private String status = "Pending";

    private String meetingType = "DOUBT"; // DOUBT or CLASS
    private String subjectName;
    private String department;

    private String googleEventId;
    private String meetLink;
    private String meetSpaceName;
    private String meetingCode;
    private String conferenceRecordName;
    private String workspaceSubscriptionName;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @com.fasterxml.jackson.annotation.JsonProperty("aptmnt_Id")
    public Long getAptmnt_Id() { return id; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @com.fasterxml.jackson.annotation.JsonProperty("st_Email")
    public String getSt_Email() { return studentEmail; }

    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }

    public String getTeacherEmail() { return teacherEmail; }
    public void setTeacherEmail(String teacherEmail) { this.teacherEmail = teacherEmail; }

    @com.fasterxml.jackson.annotation.JsonProperty("teacher_email")
    public String getTeacher_email() { return teacherEmail; }

    public String getOrganizerEmail() { return organizerEmail; }
    public void setOrganizerEmail(String organizerEmail) { this.organizerEmail = organizerEmail; }

    public Instant getPreferredDate() { return preferredDate; }
    public void setPreferredDate(Instant preferredDate) { this.preferredDate = preferredDate; }

    public Instant getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(Instant scheduledDate) { this.scheduledDate = scheduledDate; }

    public Instant getEndDate() { return endDate; }
    public void setEndDate(Instant endDate) { this.endDate = endDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMeetingType() { return meetingType; }
    public void setMeetingType(String meetingType) { this.meetingType = meetingType; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getGoogleEventId() { return googleEventId; }
    public void setGoogleEventId(String googleEventId) { this.googleEventId = googleEventId; }

    public String getMeetLink() { return meetLink; }
    public void setMeetLink(String meetLink) { this.meetLink = meetLink; }

    public String getMeetSpaceName() { return meetSpaceName; }
    public void setMeetSpaceName(String meetSpaceName) { this.meetSpaceName = meetSpaceName; }

    public String getMeetingCode() { return meetingCode; }
    public void setMeetingCode(String meetingCode) { this.meetingCode = meetingCode; }

    public String getConferenceRecordName() { return conferenceRecordName; }
    public void setConferenceRecordName(String conferenceRecordName) { this.conferenceRecordName = conferenceRecordName; }

    public String getWorkspaceSubscriptionName() { return workspaceSubscriptionName; }
    public void setWorkspaceSubscriptionName(String workspaceSubscriptionName) { this.workspaceSubscriptionName = workspaceSubscriptionName; }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    @com.fasterxml.jackson.annotation.JsonProperty("created_at")
    public Instant getCreated_at() { return createdAt; }

    @com.fasterxml.jackson.annotation.JsonProperty("updated_at")
    public Instant getUpdated_at() { return updatedAt; }
}
