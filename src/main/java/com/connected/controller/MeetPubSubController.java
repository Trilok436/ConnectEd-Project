package com.connected.controller;

import com.connected.model.MeetingAttendanceEvent;
import com.connected.repository.MeetingAttendanceRepository;
import com.connected.service.MeetPubSubService;
import com.connected.service.WorkspaceEventsService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class MeetPubSubController {

    private static final Logger log = LoggerFactory.getLogger(MeetPubSubController.class);

    private final MeetPubSubService meetPubSubService;
    private final MeetingAttendanceRepository attendanceRepository;
    private final ObjectMapper objectMapper;

    public MeetPubSubController(
            MeetPubSubService meetPubSubService,
            MeetingAttendanceRepository attendanceRepository,
            ObjectMapper objectMapper) {
        this.meetPubSubService = meetPubSubService;
        this.attendanceRepository = attendanceRepository;
        this.objectMapper = objectMapper;
    }

    @PostMapping({"/api/pubsub/webhook", "/api/webhooks/meet"})
    public ResponseEntity<Map<String, Object>> receivePushEvent(
            @RequestBody String requestBody,
            @RequestHeader(value = "ce-type", required = false, defaultValue = "") String ceType,
            @RequestHeader(value = "ce-subject", required = false, defaultValue = "") String ceSubject) {

        String decodedPayload = "{}";
        try {
            JsonNode root = objectMapper.readTree(requestBody);
            JsonNode message = root.path("message");
            if (!message.isMissingNode() && !message.isNull()) {
                String dataB64 = message.path("data").asText("");
                if (!dataB64.isBlank()) {
                    decodedPayload = new String(Base64.getDecoder().decode(dataB64), StandardCharsets.UTF_8);
                }
                JsonNode attrs = message.path("attributes");
                if (ceType.isBlank() && attrs.hasNonNull("ce-type")) {
                    ceType = attrs.path("ce-type").asText("");
                }
                if (ceSubject.isBlank() && attrs.hasNonNull("ce-subject")) {
                    ceSubject = attrs.path("ce-subject").asText("");
                }
            } else {
                decodedPayload = requestBody;
            }
        } catch (Exception e) {
            log.warn("Could not parse raw Pub/Sub webhook wrapper; passing raw body: {}", e.getMessage());
            decodedPayload = requestBody != null ? requestBody : "{}";
        }

        log.info("Received Meet Pub/Sub webhook: ceType={}, ceSubject={}", ceType, ceSubject);
        MeetingAttendanceEvent saved = meetPubSubService.processMeetEventPayload(decodedPayload, ceType, ceSubject);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("status", "processed");
        resp.put("eventId", saved.getId());
        resp.put("eventType", saved.getEventType());
        resp.put("appointmentId", saved.getAppointmentId());
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/api/meetings/{appointmentId}/attendance")
    public ResponseEntity<List<MeetingAttendanceEvent>> getAttendance(@PathVariable Long appointmentId) {
        return ResponseEntity.ok(attendanceRepository.findByAppointmentIdOrderByEventTimestampAsc(appointmentId));
    }

    @PostMapping("/api/meetings/{appointmentId}/sync")
    public ResponseEntity<?> syncParticipants(@PathVariable Long appointmentId) {
        try {
            List<MeetingAttendanceEvent> synced = meetPubSubService.syncConferenceParticipants(appointmentId, null);
            return ResponseEntity.ok(Map.of("syncedCount", synced.size(), "events", synced));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/api/meetings/{appointmentId}/subscribe")
    public ResponseEntity<?> subscribePubSub(@PathVariable Long appointmentId) {
        try {
            WorkspaceEventsService.SubscriptionResult result = meetPubSubService.subscribeAppointmentSpace(appointmentId);
            if (result.subscriptionName() != null) {
                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "subscriptionName", result.subscriptionName()
                ));
            }
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", result.error() != null ? result.error() : "Could not create Workspace Events subscription"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    @GetMapping("/api/meetings/{appointmentId}/recordings")
    public ResponseEntity<?> getRecordings(@PathVariable Long appointmentId) {
        try {
            return ResponseEntity.ok(meetPubSubService.getMeetingRecordings(appointmentId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
