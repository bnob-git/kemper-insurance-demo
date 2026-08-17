package com.kemper.insurance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kemper.insurance.model.dto.LoginRequestDTO;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.service.AuthService;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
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
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for AuthController.
 *
 * LEGACY: standalone MockMvc setup without the security filter chain.
 * Migration: @WebMvcTest(AuthController.class) + @MockBean + @WithMockUser.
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
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
            .setControllerAdvice(new com.kemper.insurance.exception.GlobalExceptionHandler())
            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
            .build();
        objectMapper = new ObjectMapper();
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private UserDTO sampleUser() {
        User user = new User("agent@kemper.com", "hashed", "Alice", "Adams", User.Role.AGENT);
        user.setId(7L);
        return UserDTO.fromEntity(user);
    }

    // --------------------------------------------------------
    // POST /api/auth/login
    // --------------------------------------------------------

    @Test
    public void testLoginReturnsToken() throws Exception {
        Map<String, Object> tokenData = new HashMap<>();
        tokenData.put("token", "jwt-token");
        tokenData.put("tokenType", "Bearer");
        tokenData.put("expiresIn", 86400);
        when(authService.login(any(LoginRequestDTO.class))).thenReturn(tokenData);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequestDTO("agent@kemper.com", "Str0ngPass"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.message", is("Login successful")))
            .andExpect(jsonPath("$.data.token", is("jwt-token")))
            .andExpect(jsonPath("$.data.tokenType", is("Bearer")));
    }

    @Test
    public void testLoginWithBadCredentialsReturns401() throws Exception {
        when(authService.login(any(LoginRequestDTO.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequestDTO("agent@kemper.com", "wrong"))))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.success", is(false)))
            .andExpect(jsonPath("$.message", is("Invalid email or password")));
    }

    @Test
    public void testLoginWithMalformedBodyReturns400() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{not-json"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success", is(false)));

        verify(authService, never()).login(any(LoginRequestDTO.class));
    }

    // --------------------------------------------------------
    // POST /api/auth/logout
    // --------------------------------------------------------

    @Test
    public void testLogoutWithAuthenticatedPrincipal() throws Exception {
        UserDetails principal = org.springframework.security.core.userdetails.User.builder()
            .username("agent@kemper.com")
            .password("hashed")
            .authorities(Collections.emptyList())
            .build();
        doNothing().when(authService).logout("agent@kemper.com");
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(principal, null, Collections.emptyList()));

        mockMvc.perform(post("/api/auth/logout"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.message", is("Logged out successfully")));

        verify(authService).logout("agent@kemper.com");
    }

    @Test
    public void testLogoutWithoutPrincipalStillSucceeds() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success", is(true)));

        verify(authService, never()).logout(org.mockito.ArgumentMatchers.anyString());
    }

    // --------------------------------------------------------
    // GET /api/auth/me
    // --------------------------------------------------------

    @Test
    public void testGetCurrentUserReturnsProfile() throws Exception {
        when(authService.getCurrentUser()).thenReturn(sampleUser());

        mockMvc.perform(get("/api/auth/me"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.email", is("agent@kemper.com")))
            .andExpect(jsonPath("$.data.role", is("AGENT")));
    }

    @Test
    public void testGetCurrentUserWhenUnauthenticatedReturnsErrorPayload() throws Exception {
        when(authService.getCurrentUser()).thenReturn(null);

        mockMvc.perform(get("/api/auth/me"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success", is(false)))
            .andExpect(jsonPath("$.message", is("Not authenticated")));
    }
}
