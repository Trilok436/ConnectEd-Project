package com.connected.controller;

import com.connected.model.AppUser;
import com.connected.model.UserRole;
import com.connected.repository.AppUserRepository;
import com.connected.repository.StudentRepository;
import com.connected.repository.TeacherRepository;
import com.connected.security.JwtAuthenticationFilter;
import com.connected.security.JwtService;
import com.connected.security.OAuth2AuthenticationSuccessHandler;
import com.connected.security.SecurityConfig;
import com.connected.security.SessionHydrationFilter;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, SessionHydrationFilter.class, JwtService.class, OAuth2AuthenticationSuccessHandler.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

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
    void returns401WhenUnauthenticatedInsteadOf404() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Not authenticated"));
    }

    @Test
    void authenticatesWithCookieEvenWhenBearerHeaderIsLiteralNull() throws Exception {
        AppUser user = new AppUser();
        user.setId(1L);
        user.setEmail("teacher@connected.edu");
        user.setName("Test Teacher");
        user.setRole(UserRole.TEACHER);
        user.setApproved(true);

        when(userRepository.findByEmailIgnoreCase("teacher@connected.edu")).thenReturn(Optional.of(user));
        String token = jwtService.generateToken(user);

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer null")
                        .cookie(new Cookie("CONNECTED_JWT", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("teacher@connected.edu"))
                .andExpect(jsonPath("$.role").value("TEACHER"));
    }
}
