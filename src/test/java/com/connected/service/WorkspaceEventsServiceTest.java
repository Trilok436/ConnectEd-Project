package com.connected.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WorkspaceEventsServiceTest {

    @Test
    void resolvesShortAndFullTopicNames() {
        WorkspaceEventsService shortTopic = new WorkspaceEventsService(new ObjectMapper(), "connected-503719", "Connected");
        assertEquals("projects/connected-503719/topics/Connected", shortTopic.resolveFullTopicName());

        WorkspaceEventsService fullTopic = new WorkspaceEventsService(
                new ObjectMapper(), "connected-503719", "projects/connected-503719/topics/Connected");
        assertEquals("projects/connected-503719/topics/Connected", fullTopic.resolveFullTopicName());
    }
}
