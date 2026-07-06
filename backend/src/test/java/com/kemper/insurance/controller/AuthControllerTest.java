package com.kemper.insurance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kemper.insurance.model.dto.LoginRequestDTO;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.service.AuthService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for {@link AuthController}.
 *
 * LEGACY: JUnit 4 + manual standalone MockMvc. See PolicyControllerTest for
 * migration notes. An {@link AuthenticationPrincipalArgumentResolver} is
 * registered so {@code @AuthenticationPrincipal} resolves from the
 * SecurityContext without a full Spring context.
 */
@RunWith(MockitoJUnitRunner.class)
public class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Before
    public void setUp() {
        // Other test classes seed a *mocked* SecurityContext via
        // SecurityContextHolder.setContext(mock); clear it so getContext()
        // returns a fresh real context that honours setAuthentication().
        SecurityContextHolder.clearContext();

        mockMvc = MockMvcBuilders.standaloneSetup(authController)
            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
            .build();
        objectMapper = new ObjectMapper();
    }

    private UserDTO sampleUser() {
        UserDTO dto = new UserDTO();
        dto.setId(3L);
        dto.setEmail("sarah.johnson@email.com");
        dto.setFirstName("Sarah");
        dto.setRole(User.Role.CUSTOMER);
        return dto;
    }

    // --------------------------------------------------------
    // POST /api/auth/login
    // --------------------------------------------------------

    @Test
    public void login_WithValidCredentials_ReturnsTokenPayload() throws Exception {
        Map<String, Object> tokenData = new HashMap<>();
        tokenData.put("token", "jwt-token-value");
        tokenData.put("tokenType", "Bearer");
        tokenData.put("expiresIn", 86400);
        tokenData.put("user", sampleUser());

        when(authService.login(any(LoginRequestDTO.class))).thenReturn(tokenData);

        LoginRequestDTO request = new LoginRequestDTO("sarah.johnson@email.com", "password1");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.message", is("Login successful")))
               .andExpect(jsonPath("$.data.token", is("jwt-token-value")))
               .andExpect(jsonPath("$.data.tokenType", is("Bearer")));

        verify(authService, times(1)).login(any(LoginRequestDTO.class));
    }

    // --------------------------------------------------------
    // POST /api/auth/logout
    // --------------------------------------------------------

    @Test
    public void logout_WithAuthenticatedPrincipal_CallsServiceAndReturnsOk() throws Exception {
        UserDetails principal = org.springframework.security.core.userdetails.User
            .withUsername("sarah.johnson@email.com")
            .password("pw")
            .authorities(Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
            .build();
        SecurityContextHolder.getContext().setAuthentication(
            new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities()));

        try {
            mockMvc.perform(post("/api/auth/logout"))
                   .andExpect(status().isOk())
                   .andExpect(jsonPath("$.success", is(true)));

            verify(authService, times(1)).logout(eq("sarah.johnson@email.com"));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    public void logout_WithoutPrincipal_ReturnsOkWithoutCallingService() throws Exception {
        SecurityContextHolder.clearContext();

        mockMvc.perform(post("/api/auth/logout"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)));
    }

    // --------------------------------------------------------
    // GET /api/auth/me
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_WhenAuthenticated_ReturnsUser() throws Exception {
        when(authService.getCurrentUser()).thenReturn(sampleUser());

        mockMvc.perform(get("/api/auth/me"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.email", is("sarah.johnson@email.com")));
    }

    @Test
    public void getCurrentUser_WhenNotAuthenticated_ReturnsErrorPayload() throws Exception {
        when(authService.getCurrentUser()).thenReturn(null);

        mockMvc.perform(get("/api/auth/me"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(false)))
               .andExpect(jsonPath("$.message", is("Not authenticated")));
    }
}
