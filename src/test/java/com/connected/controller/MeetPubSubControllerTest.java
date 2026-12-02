package com.connected.controller;

import com.connected.model.MeetingAttendanceEvent;
import com.connected.repository.AppUserRepository;
import com.connected.repository.MeetingAttendanceRepository;
import com.connected.repository.StudentRepository;
import com.connected.repository.TeacherRepository;
import com.connected.security.JwtAuthenticationFilter;
import com.connected.security.JwtService;
import com.connected.security.OAuth2AuthenticationSuccessHandler;
import com.connected.security.SecurityConfig;
import com.connected.security.SessionHydrationFilter;
import com.connected.service.MeetPubSubService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MeetPubSubController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, SessionHydrationFilter.class, JwtService.class, OAuth2AuthenticationSuccessHandler.class})
class MeetPubSubControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MeetPubSubService meetPubSubService;

    @MockitoBean
    private MeetingAttendanceRepository attendanceRepository;

    @MockitoBean
    private AppUserRepository userRepository;

    @MockitoBean
    private StudentRepository studentRepository;

    @MockitoBean
    private TeacherRepository teacherRepository;

    @MockitoBean
    private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    private OAuth2AuthorizedClientService authorizedClientService;

    @Test
    void acceptsPubSubPushOnBothWebhookRoutes() throws Exception {
        MeetingAttendanceEvent ev = new MeetingAttendanceEvent();
        ev.setId(55L);
        ev.setAppointmentId(12L);
        ev.setEventType("JOINED");

        when(meetPubSubService.processMeetEventPayload(anyString(), anyString(), anyString())).thenReturn(ev);

        String inner = Base64.getEncoder().encodeToString(
                "{\"participantSession\":{\"name\":\"conferenceRecords/c1/participants/p1/participantSessions/s1\"}}"
                        .getBytes(StandardCharsets.UTF_8));
        String pushBody = "{\"message\":{\"data\":\"" + inner + "\",\"attributes\":{\"ce-type\":\"google.workspace.meet.participant.v2.joined\",\"ce-subject\":\"//meet.googleapis.com/spaces/sp1\"}}}";

        mockMvc.perform(post("/api/pubsub/webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pushBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("processed"))
                .andExpect(jsonPath("$.eventType").value("JOINED"))
                .andExpect(jsonPath("$.appointmentId").value(12));

        mockMvc.perform(post("/api/webhooks/meet")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(pushBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("processed"));
    }
}
