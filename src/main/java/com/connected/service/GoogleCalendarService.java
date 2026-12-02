package com.connected.service;

import com.connected.model.AppUser;
import com.connected.model.Appointment;
import com.connected.repository.AppUserRepository;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.*;
import com.google.api.services.meet.v2.Meet;
import com.google.api.services.meet.v2.model.Space;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Integrates Google Meet v2 API, Google Calendar v3 API, and Google Workspace Events subscriptions.
 * Adapted from ApiCreation/GoogleMeetService + WorkspaceEventsService.
 */
@Service
public class GoogleCalendarService {

    private static final Logger log = LoggerFactory.getLogger(GoogleCalendarService.class);

    private final GoogleAuthService googleAuthService;
    private final WorkspaceEventsService workspaceEventsService;
    private final AppUserRepository userRepository;
    private final String calendarId;
    private final String timezone;
    private final String pubsubUserEmail;

    public record CalendarMeetingResult(
            String eventId,
            String meetLink,
            String meetSpaceName,
            String meetingCode,
            String workspaceSubscriptionName,
            String workspaceSubscriptionError
    ) {}

    public GoogleCalendarService(
            GoogleAuthService googleAuthService,
            WorkspaceEventsService workspaceEventsService,
            String calendarId,
            String timezone) {
        this(googleAuthService, workspaceEventsService, null, calendarId, timezone, "mahawar20031203@gmail.com");
    }

    @Autowired
    public GoogleCalendarService(
            GoogleAuthService googleAuthService,
            WorkspaceEventsService workspaceEventsService,
            AppUserRepository userRepository,
            @Value("${app.google.calendar-id:primary}") String calendarId,
            @Value("${app.google.timezone:Asia/Kolkata}") String timezone,
            @Value("${app.pubsub.user-email:mahawar20031203@gmail.com}") String pubsubUserEmail) {
        this.googleAuthService = googleAuthService;
        this.workspaceEventsService = workspaceEventsService;
        this.userRepository = userRepository;
        this.calendarId = calendarId;
        this.timezone = timezone;
        this.pubsubUserEmail = pubsubUserEmail;
    }

    public CalendarMeetingResult createMeetEvent(AppUser organizer, Appointment appointment) {
        return createMeetEvent(organizer, appointment, null, java.util.Collections.emptyList());
    }

    public CalendarMeetingResult createMeetEvent(AppUser organizer, Appointment appointment, String timeZoneOverride) {
        return createMeetEvent(organizer, appointment, timeZoneOverride, java.util.Collections.emptyList());
    }

    public CalendarMeetingResult createMeetEvent(
            AppUser organizer,
            Appointment appointment,
            String timeZoneOverride,
            List<String> extraAttendees) {
        if (organizer == null) {
            log.warn("No organizer user found; skipping Calendar & Meet API call.");
            return null;
        }

        String effectiveTimezone = (timeZoneOverride != null && !timeZoneOverride.isBlank())
                ? timeZoneOverride : timezone;

        try {
            String accessToken = googleAuthService.getValidAccessTokenForUser(organizer);
            HttpCredentialsAdapter credentialsAdapter = new HttpCredentialsAdapter(
                    GoogleCredentials.create(new AccessToken(accessToken, null))
            );

            AppUser pubsubUser = resolvePubSubUser(organizer);
            String pubsubAccessToken = accessToken;
            if (pubsubUser != null && !pubsubUser.getEmail().equalsIgnoreCase(organizer.getEmail())) {
                try {
                    pubsubAccessToken = googleAuthService.getValidAccessTokenForUser(pubsubUser);
                    log.info("Using dedicated Pub/Sub & Meet user {}", pubsubUser.getEmail());
                } catch (Exception ex) {
                    log.warn("Could not refresh token for Pub/Sub user {}, falling back to organizer {}: {}",
                            pubsubUser.getEmail(), organizer.getEmail(), ex.getMessage());
                    pubsubAccessToken = accessToken;
                }
            }
            HttpCredentialsAdapter pubsubCredentialsAdapter = new HttpCredentialsAdapter(
                    GoogleCredentials.create(new AccessToken(pubsubAccessToken, null))
            );

            var transport = GoogleNetHttpTransport.newTrustedTransport();
            var jsonFactory = GsonFactory.getDefaultInstance();

            String meetLink = null;
            String spaceName = null;
            String meetingCode = null;
            String subscriptionName = null;
            String subscriptionError = null;

            // 1. Create a Google Meet Space via Meet API v2 using dedicated Pub/Sub user so they own the space
            try {
                Meet meetService = new Meet.Builder(transport, jsonFactory, pubsubCredentialsAdapter)
                        .setApplicationName("ConnectEd")
                        .build();
                Space space = meetService.spaces().create(new Space()).execute();
                spaceName = space.getName();
                meetingCode = space.getMeetingCode();
                meetLink = space.getMeetingUri();
                log.info("Created Google Meet space {} (code={}, uri={})", spaceName, meetingCode, meetLink);
            } catch (Exception meetEx) {
                log.warn("Meet API v2 space creation failed (will fall back to Calendar conferenceData): {}", meetEx.getMessage());
            }

            // 2. Build Google Calendar Event
            Calendar calendar = new Calendar.Builder(transport, jsonFactory, credentialsAdapter)
                    .setApplicationName("ConnectEd")
                    .build();

            Instant startInstant = appointment.getScheduledDate() != null
                    ? appointment.getScheduledDate()
                    : Instant.now().plus(1, ChronoUnit.HOURS);
            Instant endInstant = (appointment.getEndDate() != null && appointment.getEndDate().isAfter(startInstant))
                    ? appointment.getEndDate()
                    : startInstant.plus(45, ChronoUnit.MINUTES);

            String baseDesc = (appointment.getDescription() != null && !appointment.getDescription().isBlank())
                    ? appointment.getDescription()
                    : "ConnectEd session between " + appointment.getTeacherEmail()
                    + (appointment.getStudentEmail() != null && !appointment.getStudentEmail().isBlank()
                    ? " and " + appointment.getStudentEmail() : "");
            String description = meetLink != null ? baseDesc + "\n\nJoin Google Meet: " + meetLink : baseDesc;

            Event event = new Event()
                    .setSummary("ConnectEd Session: " + appointment.getTopic())
                    .setDescription(description);

            event.setStart(new EventDateTime()
                    .setDateTime(new DateTime(Date.from(startInstant)))
                    .setTimeZone(effectiveTimezone));
            event.setEnd(new EventDateTime()
                    .setDateTime(new DateTime(Date.from(endInstant)))
                    .setTimeZone(effectiveTimezone));

            java.util.Set<String> attendeeSet = new java.util.LinkedHashSet<>();
            if (appointment.getTeacherEmail() != null && appointment.getTeacherEmail().contains("@")) {
                attendeeSet.add(appointment.getTeacherEmail().trim().toLowerCase());
            }
            if (appointment.getStudentEmail() != null && appointment.getStudentEmail().contains("@")) {
                attendeeSet.add(appointment.getStudentEmail().trim().toLowerCase());
            }
            if (extraAttendees != null) {
                for (String email : extraAttendees) {
                    if (email != null && email.contains("@")) {
                        attendeeSet.add(email.trim().toLowerCase());
                    }
                }
            }
            List<EventAttendee> attendees = attendeeSet.stream()
                    .map(e -> new EventAttendee().setEmail(e))
                    .toList();
            if (!attendees.isEmpty()) {
                event.setAttendees(attendees);
            }

            Calendar.Events.Insert insertCall;
            if (meetLink != null) {
                event.setLocation(meetLink);
                ConferenceData conferenceData = new ConferenceData();
                EntryPoint entryPoint = new EntryPoint()
                        .setEntryPointType("video")
                        .setUri(meetLink)
                        .setLabel(meetLink);
                conferenceData.setEntryPoints(Collections.singletonList(entryPoint));
                event.setConferenceData(conferenceData);
                insertCall = calendar.events().insert(calendarId, event).setSendUpdates("all");
            } else {
                ConferenceSolutionKey solutionKey = new ConferenceSolutionKey().setType("hangoutsMeet");
                CreateConferenceRequest conferenceRequest = new CreateConferenceRequest()
                        .setRequestId("connected-" + UUID.randomUUID())
                        .setConferenceSolutionKey(solutionKey);
                event.setConferenceData(new ConferenceData().setCreateRequest(conferenceRequest));
                insertCall = calendar.events().insert(calendarId, event)
                        .setConferenceDataVersion(1)
                        .setSendUpdates("all");
            }

            Event created = insertCall.execute();
            if (meetLink == null) {
                meetLink = created.getHangoutLink();
            }
            if (spaceName == null && created.getConferenceData() != null
                    && created.getConferenceData().getConferenceId() != null) {
                meetingCode = created.getConferenceData().getConferenceId();
                spaceName = "spaces/" + meetingCode;
            }

            // 3. Subscribe to Workspace Events on Pub/Sub using dedicated Pub/Sub user
            if (spaceName != null) {
                WorkspaceEventsService.SubscriptionResult subResult =
                        workspaceEventsService.createParticipantSubscriptionWithStatus(pubsubAccessToken, spaceName);
                subscriptionName = subResult.subscriptionName();
                subscriptionError = subResult.error();
            }

            log.info("Created Google Calendar event {} with Meet link {}", created.getId(), meetLink);
            return new CalendarMeetingResult(created.getId(), meetLink, spaceName, meetingCode, subscriptionName, subscriptionError);
        } catch (Exception e) {
            log.error("Failed to create Google Calendar / Meet event for appointment {}", appointment.getId(), e);
            return null;
        }
    }

    public void deleteEvent(AppUser organizer, String googleEventId) {
        if (organizer == null || googleEventId == null || googleEventId.isBlank()) {
            return;
        }
        try {
            String accessToken = googleAuthService.getValidAccessTokenForUser(organizer);
            HttpCredentialsAdapter credentialsAdapter = new HttpCredentialsAdapter(
                    GoogleCredentials.create(new AccessToken(accessToken, null))
            );
            Calendar calendar = new Calendar.Builder(
                    GoogleNetHttpTransport.newTrustedTransport(),
                    GsonFactory.getDefaultInstance(),
                    credentialsAdapter)
                    .setApplicationName("ConnectEd")
                    .build();
            calendar.events().delete(calendarId, googleEventId).execute();
            log.info("Deleted Google Calendar event {}", googleEventId);
        } catch (Exception e) {
            log.warn("Could not delete Google Calendar event {}: {}", googleEventId, e.getMessage());
        }
    }

    private AppUser resolvePubSubUser(AppUser fallbackOrganizer) {
        if (userRepository != null && pubsubUserEmail != null && !pubsubUserEmail.isBlank()) {
            AppUser dedicated = userRepository.findByEmailIgnoreCase(pubsubUserEmail.trim()).orElse(null);
            if (dedicated != null && ((dedicated.getGoogleRefreshToken() != null && !dedicated.getGoogleRefreshToken().isBlank())
                    || (dedicated.getGoogleAccessToken() != null && !dedicated.getGoogleAccessToken().isBlank()))) {
                return dedicated;
            }
        }
        return fallbackOrganizer;
    }
}
