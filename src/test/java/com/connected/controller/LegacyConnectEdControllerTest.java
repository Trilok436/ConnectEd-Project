package com.connected.controller;

import com.connected.repository.AppUserRepository;
import com.connected.repository.AppointmentRepository;
import com.connected.repository.StudentRepository;
import com.connected.repository.TeacherRepository;
import com.connected.security.JwtAuthenticationFilter;
import com.connected.security.JwtService;
import com.connected.security.OAuth2AuthenticationSuccessHandler;
import com.connected.security.SecurityConfig;
import com.connected.security.SessionHydrationFilter;
import com.connected.service.EmailService;
import com.connected.service.GoogleCalendarService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.connected.model.AppUser;
import com.connected.model.Appointment;
import com.connected.model.UserRole;
import java.util.Optional;

@WebMvcTest(LegacyConnectEdController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, SessionHydrationFilter.class, JwtService.class, OAuth2AuthenticationSuccessHandler.class})
class LegacyConnectEdControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppUserRepository userRepository;

    @MockitoBean
    private StudentRepository studentRepository;

    @MockitoBean
    private TeacherRepository teacherRepository;

    @MockitoBean
    private AppointmentRepository appointmentRepository;

    @MockitoBean
    private GoogleCalendarService googleCalendarService;

    @MockitoBean
    private EmailService emailService;

    @MockitoBean
    private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    private OAuth2AuthorizedClientService authorizedClientService;

    @Test
    void homeForwardsToIndexJsp() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/Index.jsp"));
    }

    @Test
    void unauthenticatedAdminDashboardRedirectsToUniversalLoginJsp() throws Exception {
        mockMvc.perform(get("/Admin/Dashboard.jsp"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/UniversalLogin.jsp"));
    }

    @Test
    @WithMockUser(username = "admin@connected.edu", roles = "ADMIN")
    void adminDashboardApiReturnsLegacyFieldNames() throws Exception {
        when(studentRepository.count()).thenReturn(10L);
        when(teacherRepository.count()).thenReturn(4L);
        when(appointmentRepository.count()).thenReturn(7L);

        mockMvc.perform(get("/AdminDashboardApi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_Student").value(10))
                .andExpect(jsonPath("$.total_Teacher").value(4))
                .andExpect(jsonPath("$.total_Appointments").value(7));
    }

    @Test
    @WithMockUser(username = "priya@connected.edu", roles = "TEACHER")
    void createMeetingCreatesGoogleMeetAndCalendarEvent() throws Exception {
        AppUser teacher = new AppUser();
        teacher.setId(2L);
        teacher.setEmail("priya@connected.edu");
        teacher.setName("Priya Sharma");
        teacher.setRole(UserRole.TEACHER);
        teacher.setGoogleAccessToken("ya29.test-token");

        when(userRepository.findByEmailIgnoreCase("priya@connected.edu")).thenReturn(Optional.of(teacher));
        when(googleCalendarService.createMeetEvent(any(), any(), any(), any()))
                .thenReturn(new GoogleCalendarService.CalendarMeetingResult(
                        "evt-1", "https://meet.google.com/abc-defg-hij", "spaces/abc-defg-hij", "abc-defg-hij", "sub-1", null
                ));
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> {
            Appointment a = inv.getArgument(0);
            a.setId(99L);
            return a;
        });

        mockMvc.perform(post("/create-meeting")
                        .param("title", "Calculus Doubt Session")
                        .param("description", "Chapter 3 Q&A")
                        .param("studentEmail", "aarav@connected.edu")
                        .param("startDateTime", "2026-12-05T10:00:00Z")
                        .param("endDateTime", "2026-12-05T10:45:00Z")
                        .param("timeZone", "Asia/Kolkata"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.meetLink").value("https://meet.google.com/abc-defg-hij"))
                .andExpect(jsonPath("$.meetingCode").value("abc-defg-hij"))
                .andExpect(jsonPath("$.meetSpaceName").value("spaces/abc-defg-hij"));
    }
}
