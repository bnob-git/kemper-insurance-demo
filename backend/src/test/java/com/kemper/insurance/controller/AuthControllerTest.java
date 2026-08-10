package com.kemper.insurance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kemper.insurance.model.dto.ApiResponseDTO;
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
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for AuthController.
 *
 * LEGACY: JUnit 4 + standalone MockMvc — see PolicyControllerTest for migration notes.
 */
@RunWith(MockitoJUnitRunner.class)
public class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private UserDTO testUserDTO;

    @Before
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
        objectMapper = new ObjectMapper();

        testUserDTO = new UserDTO();
        testUserDTO.setId(1L);
        testUserDTO.setEmail("j.martinez@kemper.com");
        testUserDTO.setFirstName("Jose");
        testUserDTO.setLastName("Martinez");
        testUserDTO.setRole(User.Role.AGENT);
        testUserDTO.setActive(true);
    }

    // --------------------------------------------------------
    // POST /api/auth/login
    // --------------------------------------------------------

    @Test
    public void login_WithValidCredentials_ReturnsTokenPayload() throws Exception {
        Map<String, Object> tokenData = new LinkedHashMap<>();
        tokenData.put("token", "jwt-token");
        tokenData.put("tokenType", "Bearer");
        tokenData.put("expiresIn", 86400);
        tokenData.put("user", testUserDTO);

        when(authService.login(any(LoginRequestDTO.class))).thenReturn(tokenData);

        LoginRequestDTO request = new LoginRequestDTO("j.martinez@kemper.com", "Str0ngPass");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.message", is("Login successful")))
               .andExpect(jsonPath("$.data.token", is("jwt-token")))
               .andExpect(jsonPath("$.data.tokenType", is("Bearer")))
               .andExpect(jsonPath("$.data.user.email", is("j.martinez@kemper.com")));

        verify(authService, times(1)).login(any(LoginRequestDTO.class));
    }

    @Test(expected = Exception.class)
    public void login_WithBadCredentials_PropagatesAuthenticationFailure() throws Exception {
        when(authService.login(any(LoginRequestDTO.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        LoginRequestDTO request = new LoginRequestDTO("j.martinez@kemper.com", "wrong");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }

    // --------------------------------------------------------
    // POST /api/auth/logout
    // --------------------------------------------------------

    @Test
    public void logout_WithoutAuthenticatedPrincipal_StillReturnsSuccess() {
        // @AuthenticationPrincipal resolves to null when nobody is authenticated
        ApiResponseDTO<Void> body = authController.logout(null).getBody();

        assertNotNull(body);
        assertTrue(body.isSuccess());
        assertEquals("Logged out successfully", body.getMessage());
        verify(authService, never()).logout(anyString());
    }

    @Test
    public void logout_WithAuthenticatedPrincipal_DelegatesToService() {
        UserDetails principal = org.springframework.security.core.userdetails.User.builder()
            .username("j.martinez@kemper.com")
            .password("hash")
            .authorities(java.util.Collections.emptyList())
            .build();
        doNothing().when(authService).logout("j.martinez@kemper.com");

        authController.logout(principal);

        verify(authService, times(1)).logout("j.martinez@kemper.com");
    }

    @Test(expected = IllegalStateException.class)
    public void logout_WhenServiceFails_PropagatesException() {
        UserDetails principal = org.springframework.security.core.userdetails.User.builder()
            .username("j.martinez@kemper.com")
            .password("hash")
            .authorities(java.util.Collections.emptyList())
            .build();
        doThrow(new IllegalStateException("session store down"))
            .when(authService).logout(anyString());

        authController.logout(principal);
    }

    // --------------------------------------------------------
    // GET /api/auth/me
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_WhenAuthenticated_ReturnsUser() throws Exception {
        when(authService.getCurrentUser()).thenReturn(testUserDTO);

        mockMvc.perform(get("/api/auth/me"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.email", is("j.martinez@kemper.com")))
               .andExpect(jsonPath("$.data.role", is("AGENT")));
    }

    @Test
    public void getCurrentUser_WhenNotAuthenticated_ReturnsErrorEnvelopeWith200() throws Exception {
        when(authService.getCurrentUser()).thenReturn(null);

        mockMvc.perform(get("/api/auth/me"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(false)))
               .andExpect(jsonPath("$.message", is("Not authenticated")))
               // ApiResponseDTO is serialised with NON_NULL inclusion
               .andExpect(jsonPath("$.data").doesNotExist());
    }
}
