package com.connected.service;

import com.connected.model.AppUser;
import com.connected.model.Appointment;
import com.connected.model.MeetingAttendanceEvent;
import com.connected.repository.AppUserRepository;
import com.connected.repository.AppointmentRepository;
import com.connected.repository.MeetingAttendanceRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;
import com.google.api.services.meet.v2.Meet;
import com.google.api.services.meet.v2.model.ConferenceRecord;
import com.google.api.services.meet.v2.model.ListConferenceRecordsResponse;
import com.google.api.services.meet.v2.model.ListParticipantsResponse;
import com.google.api.services.meet.v2.model.Participant;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.pubsub.v1.AckReplyConsumer;
import com.google.cloud.pubsub.v1.MessageReceiver;
import com.google.cloud.pubsub.v1.Subscriber;
import com.google.pubsub.v1.ProjectSubscriptionName;
import com.google.pubsub.v1.PubsubMessage;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

/**
 * Handles Google Cloud Pub/Sub (both Push webhooks and Pull subscriber) for Google Meet
 * Workspace Events (participant joined/left and conference ended), plus Meet v2 participant
 * syncing and Drive recording lookup adapted from ApiCreation/MeetWebhookController + MeetReportService.
 */
@Service
public class MeetPubSubService {

    private static final Logger log = LoggerFactory.getLogger(MeetPubSubService.class);

    private final MeetingAttendanceRepository attendanceRepository;
    private final AppointmentRepository appointmentRepository;
    private final AppUserRepository userRepository;
    private final GoogleAuthService googleAuthService;
    private final WorkspaceEventsService workspaceEventsService;
    private final ObjectMapper objectMapper;
    private final boolean pubsubEnabled;
    private final String projectId;
    private final String subscriptionId;
    private final String pubsubUserEmail;

    private Subscriber subscriber;

    public MeetPubSubService(
            MeetingAttendanceRepository attendanceRepository,
            AppointmentRepository appointmentRepository,
            AppUserRepository userRepository,
            GoogleAuthService googleAuthService,
            WorkspaceEventsService workspaceEventsService,
            ObjectMapper objectMapper,
            boolean pubsubEnabled,
            String projectId,
            String subscriptionId) {
        this(attendanceRepository, appointmentRepository, userRepository, googleAuthService,
                workspaceEventsService, objectMapper, pubsubEnabled, projectId, subscriptionId,
                "mahawar20031203@gmail.com");
    }

    @Autowired
    public MeetPubSubService(
            MeetingAttendanceRepository attendanceRepository,
            AppointmentRepository appointmentRepository,
            AppUserRepository userRepository,
            GoogleAuthService googleAuthService,
            WorkspaceEventsService workspaceEventsService,
            ObjectMapper objectMapper,
            @Value("${app.pubsub.enabled:false}") boolean pubsubEnabled,
            @Value("${app.pubsub.project-id:connected-503719}") String projectId,
            @Value("${app.pubsub.subscription-id:Connect}") String subscriptionId,
            @Value("${app.pubsub.user-email:mahawar20031203@gmail.com}") String pubsubUserEmail) {
        this.attendanceRepository = attendanceRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.googleAuthService = googleAuthService;
        this.workspaceEventsService = workspaceEventsService;
        this.objectMapper = objectMapper;
        this.pubsubEnabled = pubsubEnabled;
        this.projectId = projectId;
        this.subscriptionId = subscriptionId;
        this.pubsubUserEmail = pubsubUserEmail;
    }

    @PostConstruct
    public void startPullSubscriber() {
        if (!pubsubEnabled) {
            log.info("Google Pub/Sub pull subscriber is disabled (app.pubsub.enabled=false). Push webhooks remain active.");
            return;
        }
        try {
            ProjectSubscriptionName subscriptionName = resolveSubscriptionName();
            MessageReceiver receiver = (PubsubMessage message, AckReplyConsumer consumer) -> {
                try {
                    String payload = message.getData().toStringUtf8();
                    String eventTypeHeader = message.getAttributesOrDefault("ce-type", "");
                    String ceSubject = message.getAttributesOrDefault("ce-subject", "");
                    processMeetEventPayload(payload, eventTypeHeader, ceSubject);
                    consumer.ack();
                } catch (Exception e) {
                    log.error("Failed to process Pub/Sub message {}", message.getMessageId(), e);
                    consumer.nack();
                }
            };
            subscriber = Subscriber.newBuilder(subscriptionName, receiver).build();
            subscriber.startAsync().awaitRunning();
            log.info("Started Google Pub/Sub pull subscriber on {}", subscriptionName);
        } catch (Exception e) {
            log.error("Could not start Google Pub/Sub pull subscriber", e);
        }
    }

    @PreDestroy
    public void stopPullSubscriber() {
        if (subscriber != null) {
            subscriber.stopAsync();
        }
    }

    public ProjectSubscriptionName resolveSubscriptionName() {
        if (subscriptionId != null && subscriptionId.startsWith("projects/")) {
            return ProjectSubscriptionName.parse(subscriptionId);
        }
        return ProjectSubscriptionName.of(projectId, subscriptionId);
    }

    public MeetingAttendanceEvent processMeetEventPayload(String jsonPayload, String ceType) {
        return processMeetEventPayload(jsonPayload, ceType, "");
    }

    public MeetingAttendanceEvent processMeetEventPayload(String jsonPayload, String ceType, String ceSubject) {
        MeetingAttendanceEvent event = new MeetingAttendanceEvent();
        event.setRawPayload(jsonPayload);
        event.setEventTimestamp(Instant.now());

        String resolvedType = resolveEventType(ceType, jsonPayload);
        event.setEventType(resolvedType);

        String spaceName = extractSpaceFromSubject(ceSubject);
        String conferenceRecordName = null;

        try {
            JsonNode root = objectMapper.readTree(jsonPayload);

            String sessionResourceName = firstNonEmpty(
                    root.path("participantSession").path("name").asText(null),
                    root.path("participantSession").asText(null)
            );
            event.setParticipantSessionName(sessionResourceName);

            conferenceRecordName = firstNonEmpty(
                    root.path("conferenceRecord").path("name").asText(null),
                    root.path("conferenceRecord").asText(null),
                    root.path("conferenceRecordId").asText(null),
                    extractConferenceRecordFromSession(sessionResourceName)
            );

            String payloadSpace = firstNonEmpty(
                    root.path("conferenceRecord").path("space").asText(null),
                    root.path("space").path("name").asText(null),
                    root.path("space").asText(null),
                    root.path("meetSpaceName").asText(null)
            );
            if (payloadSpace != null && !payloadSpace.isBlank()) {
                spaceName = normalizeSpaceName(payloadSpace);
            }

            String email = firstNonEmpty(
                    root.path("participantEmail").asText(null),
                    root.path("email").asText(null),
                    root.path("participant").path("signedinUser").path("user").asText(null)
            );
            String displayName = firstNonEmpty(
                    root.path("participantName").asText(null),
                    root.path("displayName").asText(null),
                    root.path("participant").path("signedinUser").path("displayName").asText(null)
            );

            event.setMeetSpaceName(spaceName);
            event.setConferenceRecordId(conferenceRecordName);
            event.setParticipantEmail(email);
            event.setParticipantName(displayName);
        } catch (Exception e) {
            log.warn("Could not parse structured fields from Meet event payload; storing raw payload.", e);
            event.setMeetSpaceName(spaceName);
        }

        Appointment matchedAppt = resolveAppointment(spaceName);
        if (matchedAppt != null) {
            event.setAppointmentId(matchedAppt.getId());
            if (conferenceRecordName != null && !conferenceRecordName.isBlank()) {
                matchedAppt.setConferenceRecordName(conferenceRecordName);
                appointmentRepository.save(matchedAppt);
            }
            if ((event.getParticipantName() == null || event.getParticipantName().isBlank())
                    && event.getParticipantSessionName() != null
                    && ("JOINED".equals(resolvedType) || "LEFT".equals(resolvedType))) {
                enrichParticipantDetails(matchedAppt, event);
            }
        }

        MeetingAttendanceEvent saved = attendanceRepository.save(event);

        // When a conference ends, automatically sync full participant report via Meet API v2
        if ("ENDED".equals(resolvedType) && matchedAppt != null && conferenceRecordName != null) {
            syncConferenceParticipantsAsync(matchedAppt.getId(), conferenceRecordName);
        }

        return saved;
    }

    public WorkspaceEventsService.SubscriptionResult subscribeAppointmentSpace(Long appointmentId) throws Exception {
        Appointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + appointmentId));
        if (appt.getMeetSpaceName() == null || appt.getMeetSpaceName().isBlank()) {
            return new WorkspaceEventsService.SubscriptionResult(null, "Appointment has no Meet space name yet.");
        }
        AppUser organizer = resolvePubSubUser(appt);
        if (organizer == null) {
            return new WorkspaceEventsService.SubscriptionResult(null, "No Google OAuth2 organizer found for this appointment.");
        }
        String accessToken = googleAuthService.getValidAccessTokenForUser(organizer);
        WorkspaceEventsService.SubscriptionResult res =
                workspaceEventsService.createParticipantSubscriptionWithStatus(accessToken, appt.getMeetSpaceName());
        if (res.subscriptionName() != null) {
            appt.setWorkspaceSubscriptionName(res.subscriptionName());
            appointmentRepository.save(appt);
        }
        return res;
    }

    private void enrichParticipantDetails(Appointment appt, MeetingAttendanceEvent event) {
        try {
            String sessionName = event.getParticipantSessionName();
            if (sessionName == null || !sessionName.contains("/participantSessions/")) {
                return;
            }
            String participantResource = sessionName.substring(0, sessionName.indexOf("/participantSessions/"));
            AppUser organizer = resolvePubSubUser(appt);
            if (organizer == null) return;
            String accessToken = googleAuthService.getValidAccessTokenForUser(organizer);
            Meet meetService = buildMeetClient(accessToken);
            Participant gp = meetService.conferenceRecords().participants().get(participantResource).execute();
            if (gp.getSignedinUser() != null) {
                event.setParticipantName(gp.getSignedinUser().getDisplayName());
                event.setParticipantEmail(gp.getSignedinUser().getUser());
                event.setUserType("Signed In User");
            } else if (gp.getAnonymousUser() != null) {
                event.setParticipantName(gp.getAnonymousUser().getDisplayName());
                event.setUserType("Anonymous Guest");
            } else if (gp.getPhoneUser() != null) {
                event.setParticipantName(gp.getPhoneUser().getDisplayName());
                event.setUserType("Phone In");
            }
            if (gp.getEarliestStartTime() != null) {
                event.setJoinTime(gp.getEarliestStartTime().toString());
            }
            if (gp.getLatestEndTime() != null) {
                event.setLeaveTime(gp.getLatestEndTime().toString());
            }
        } catch (Exception e) {
            log.debug("Could not enrich live participant details: {}", e.getMessage());
        }
    }

    @Async
    public void syncConferenceParticipantsAsync(Long appointmentId, String conferenceRecordName) {
        try {
            syncConferenceParticipants(appointmentId, conferenceRecordName);
        } catch (Exception e) {
            log.error("Async participant sync failed for appointment {}", appointmentId, e);
        }
    }

    public List<MeetingAttendanceEvent> syncConferenceParticipants(Long appointmentId, String conferenceRecordNameOverride) throws Exception {
        Appointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + appointmentId));

        AppUser organizer = resolvePubSubUser(appt);
        if (organizer == null) {
            throw new IllegalStateException("No Google OAuth2 organizer found for appointment " + appointmentId);
        }

        String accessToken = googleAuthService.getValidAccessTokenForUser(organizer);
        Meet meetService = buildMeetClient(accessToken);

        String confName = firstNonEmpty(conferenceRecordNameOverride, appt.getConferenceRecordName());
        if (confName == null && appt.getMeetSpaceName() != null) {
            String filter = "space.name=\"" + appt.getMeetSpaceName() + "\"";
            ListConferenceRecordsResponse confs = meetService.conferenceRecords().list().setFilter(filter).execute();
            if ((confs.getConferenceRecords() == null || confs.getConferenceRecords().isEmpty())
                    && appt.getMeetingCode() != null && !appt.getMeetingCode().isBlank()) {
                String codeFilter = "space.meeting_code=\"" + appt.getMeetingCode() + "\"";
                confs = meetService.conferenceRecords().list().setFilter(codeFilter).execute();
            }
            if (confs.getConferenceRecords() != null && !confs.getConferenceRecords().isEmpty()) {
                ConferenceRecord latest = confs.getConferenceRecords().get(0);
                confName = latest.getName();
                appt.setConferenceRecordName(confName);
                appointmentRepository.save(appt);
            }
        }

        if (confName == null) {
            return List.of();
        }

        ListParticipantsResponse response = meetService.conferenceRecords().participants().list(confName).execute();
        List<Participant> participants = response.getParticipants();
        if (participants == null || participants.isEmpty()) {
            return List.of();
        }

        List<MeetingAttendanceEvent> synced = new ArrayList<>();
        for (Participant gp : participants) {
            String displayName = null;
            String userId = null;
            String userType = "Unknown";

            if (gp.getSignedinUser() != null) {
                displayName = gp.getSignedinUser().getDisplayName();
                userId = gp.getSignedinUser().getUser();
                userType = "Signed In User";
            } else if (gp.getAnonymousUser() != null) {
                displayName = gp.getAnonymousUser().getDisplayName();
                userType = "Anonymous Guest";
            } else if (gp.getPhoneUser() != null) {
                displayName = gp.getPhoneUser().getDisplayName();
                userType = "Phone In";
            }

            if (attendanceRepository.existsByAppointmentIdAndConferenceRecordIdAndParticipantNameAndEventType(
                    appt.getId(), confName, displayName, "SYNCED")) {
                continue;
            }

            MeetingAttendanceEvent ev = new MeetingAttendanceEvent();
            ev.setAppointmentId(appt.getId());
            ev.setMeetSpaceName(appt.getMeetSpaceName());
            ev.setConferenceRecordId(confName);
            ev.setParticipantName(displayName);
            ev.setParticipantEmail(userId);
            ev.setUserType(userType);
            ev.setJoinTime(gp.getEarliestStartTime() != null ? gp.getEarliestStartTime().toString() : null);
            ev.setLeaveTime(gp.getLatestEndTime() != null ? gp.getLatestEndTime().toString() : null);
            ev.setEventType("SYNCED");
            ev.setEventTimestamp(Instant.now());
            synced.add(attendanceRepository.save(ev));
        }

        log.info("Synced {} Meet participant records for appointment {}", synced.size(), appt.getId());
        return synced;
    }

    public List<Map<String, Object>> getMeetingRecordings(Long appointmentId) throws Exception {
        Appointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + appointmentId));

        String meetingCode = appt.getMeetingCode();
        if ((meetingCode == null || meetingCode.isBlank()) && appt.getMeetSpaceName() != null) {
            meetingCode = appt.getMeetSpaceName().replace("spaces/", "");
        }
        if (meetingCode == null || meetingCode.isBlank()) {
            return List.of();
        }

        AppUser organizer = resolvePubSubUser(appt);
        if (organizer == null) {
            return List.of();
        }

        String accessToken = googleAuthService.getValidAccessTokenForUser(organizer);
        HttpCredentialsAdapter credentialsAdapter = new HttpCredentialsAdapter(
                GoogleCredentials.create(new AccessToken(accessToken, null))
        );
        Drive driveService = new Drive.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                credentialsAdapter)
                .setApplicationName("ConnectEd")
                .build();

        String safeCode = meetingCode.replace("'", "");
        FileList files = driveService.files().list()
                .setQ("mimeType='video/mp4' and name contains '" + safeCode + "'")
                .setFields("files(id,name,createdTime,size,webViewLink)")
                .execute();

        if (files.getFiles() == null) {
            return List.of();
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (File f : files.getFiles()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", f.getId());
            item.put("name", f.getName());
            item.put("createdTime", f.getCreatedTime() != null ? f.getCreatedTime().toString() : null);
            item.put("size", f.getSize());
            item.put("webViewLink", f.getWebViewLink());
            result.add(item);
        }
        return result;
    }

    private Meet buildMeetClient(String accessToken) throws Exception {
        HttpCredentialsAdapter credentialsAdapter = new HttpCredentialsAdapter(
                GoogleCredentials.create(new AccessToken(accessToken, null))
        );
        return new Meet.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                credentialsAdapter)
                .setApplicationName("ConnectEd")
                .build();
    }

    private AppUser resolvePubSubUser(Appointment appt) {
        if (pubsubUserEmail != null && !pubsubUserEmail.isBlank()) {
            Optional<AppUser> dedicated = userRepository.findByEmailIgnoreCase(pubsubUserEmail.trim());
            if (dedicated.isPresent()) {
                AppUser u = dedicated.get();
                if ((u.getGoogleRefreshToken() != null && !u.getGoogleRefreshToken().isBlank())
                        || (u.getGoogleAccessToken() != null && !u.getGoogleAccessToken().isBlank())) {
                    return u;
                }
            }
        }
        return resolveOrganizer(appt);
    }

    private AppUser resolveOrganizer(Appointment appt) {
        if (appt.getOrganizerEmail() != null) {
            Optional<AppUser> org = userRepository.findByEmailIgnoreCase(appt.getOrganizerEmail());
            if (org.isPresent()) return org.get();
        }
        return userRepository.findByEmailIgnoreCase(appt.getTeacherEmail()).orElse(null);
    }

    private Appointment resolveAppointment(String spaceName) {
        if (spaceName == null || spaceName.isBlank()) {
            return null;
        }
        Optional<Appointment> bySpace = appointmentRepository.findByMeetSpaceName(spaceName);
        if (bySpace.isPresent()) {
            return bySpace.get();
        }
        String code = spaceName.replace("spaces/", "");
        return appointmentRepository.findByMeetingCode(code).orElse(null);
    }

    private String resolveEventType(String ceType, String payload) {
        String combined = ((ceType != null ? ceType : "") + " " + (payload != null ? payload : "")).toLowerCase();
        if (combined.contains("conference.v2.ended") || combined.contains("ended")) {
            return "ENDED";
        }
        if (combined.contains("left") || combined.contains("leave")) {
            return "LEFT";
        }
        return "JOINED";
    }

    private String extractSpaceFromSubject(String ceSubject) {
        if (ceSubject != null && ceSubject.contains("spaces/")) {
            return ceSubject.substring(ceSubject.indexOf("spaces/"));
        }
        return null;
    }

    private String normalizeSpaceName(String value) {
        if (value == null || value.isBlank()) return null;
        if (value.contains("spaces/")) {
            return value.substring(value.indexOf("spaces/"));
        }
        return "spaces/" + value;
    }

    private String extractConferenceRecordFromSession(String sessionName) {
        if (sessionName != null && sessionName.contains("/participants/")) {
            return sessionName.substring(0, sessionName.indexOf("/participants/"));
        }
        return null;
    }

    private String firstNonEmpty(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v;
            }
        }
        return null;
    }
}
