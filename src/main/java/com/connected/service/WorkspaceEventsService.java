package com.connected.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Registers Google Workspace Events subscriptions on Google Meet spaces so
 * join/leave/conference lifecycle events are published to Cloud Pub/Sub.
 * Adapted from ApiCreation/WorkspaceEventsService.
 */
@Service
public class WorkspaceEventsService {

    private static final Logger log = LoggerFactory.getLogger(WorkspaceEventsService.class);
    private static final String SUBSCRIPTIONS_URL = "https://workspaceevents.googleapis.com/v1/subscriptions";

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper;
    private final String projectId;
    private final String topicId;

    public record SubscriptionResult(String subscriptionName, String error) {}

    public WorkspaceEventsService(
            ObjectMapper objectMapper,
            @Value("${app.pubsub.project-id:connected-503719}") String projectId,
            @Value("${app.pubsub.topic-id:Connected}") String topicId) {
        this.objectMapper = objectMapper;
        this.projectId = projectId;
        this.topicId = topicId;
    }

    public String resolveFullTopicName() {
        if (topicId != null && topicId.startsWith("projects/")) {
            return topicId;
        }
        return "projects/" + projectId + "/topics/" + topicId;
    }

    /**
     * Subscribes to Meet conference & participant events for the given space (e.g. "spaces/abc-defg-hij").
     */
    public String createParticipantSubscription(String accessToken, String spaceName) {
        return createParticipantSubscriptionWithStatus(accessToken, spaceName).subscriptionName();
    }

    public SubscriptionResult createParticipantSubscriptionWithStatus(String accessToken, String spaceName) {
        if (accessToken == null || accessToken.isBlank() || spaceName == null || spaceName.isBlank()) {
            return new SubscriptionResult(null, "Missing access token or Meet space name");
        }

        String normalizedSpace = spaceName.startsWith("spaces/") ? spaceName : "spaces/" + spaceName;
        String targetResource = "//meet.googleapis.com/" + normalizedSpace;

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new HashMap<>();
        body.put("targetResource", targetResource);
        body.put("eventTypes", List.of(
                "google.workspace.meet.conference.v2.started",
                "google.workspace.meet.conference.v2.ended",
                "google.workspace.meet.participant.v2.joined",
                "google.workspace.meet.participant.v2.left"
        ));
        body.put("notificationEndpoint", Map.of("pubsubTopic", resolveFullTopicName()));
        body.put("payloadOptions", Map.of("includeResource", false));

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(SUBSCRIPTIONS_URL, request, String.class);
            String responseBody = response.getBody();
            log.info("Created Workspace Events subscription for {} -> {}", normalizedSpace, responseBody);
            if (responseBody != null) {
                JsonNode node = objectMapper.readTree(responseBody);
                String name = node.path("response").path("name").asText(null);
                if (name == null || name.isBlank()) {
                    name = node.path("name").asText(null);
                }
                return new SubscriptionResult(name != null && !name.isBlank() ? name : responseBody, null);
            }
            return new SubscriptionResult(null, "Empty response from Workspace Events API");
        } catch (HttpStatusCodeException httpEx) {
            String errBody = httpEx.getResponseBodyAsString();
            String msg = "Workspace Events API error (" + httpEx.getStatusCode() + "): " + errBody;
            log.warn("Could not create Workspace Events subscription for {}: {}", normalizedSpace, msg);
            return new SubscriptionResult(null, msg);
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            log.warn("Could not create Workspace Events subscription for {}: {}", normalizedSpace, msg);
            return new SubscriptionResult(null, msg);
        }
    }
}
