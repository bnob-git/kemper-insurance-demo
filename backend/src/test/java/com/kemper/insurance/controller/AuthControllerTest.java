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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.security.Principal;
import java.util.Collections;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@RunWith(MockitoJUnitRunner.class)
public class AuthControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Before
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
            .setCustomArgumentResolvers(
                new org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver())
            .build();
        objectMapper = new ObjectMapper();
    }

    // --------------------------------------------------------
    // POST /api/auth/login
    // --------------------------------------------------------

    @Test
    public void login_ValidRequest_ReturnsOkWithToken() throws Exception {
        LoginRequestDTO loginReq = new LoginRequestDTO();
        loginReq.setEmail("agent@kemper.com");
        loginReq.setPassword("password123");

        Map<String, Object> tokenData = new HashMap<>();
        tokenData.put("token", "jwt-token");
        tokenData.put("tokenType", "Bearer");

        when(authService.login(any(LoginRequestDTO.class))).thenReturn(tokenData);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginReq)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.token").value("jwt-token"));
    }

    // --------------------------------------------------------
    // POST /api/auth/logout
    // --------------------------------------------------------

    @Test
    public void logout_WithAuthPrincipal_ReturnsOkAndCallsService() throws Exception {
        org.springframework.security.core.userdetails.UserDetails userDetails =
            org.springframework.security.core.userdetails.User.builder()
                .username("agent@kemper.com")
                .password("password")
                .authorities("ROLE_AGENT")
                .build();
        UsernamePasswordAuthenticationToken auth =
            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

        mockMvc.perform(post("/api/auth/logout").principal(auth))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value("Logged out successfully"));
    }

    // --------------------------------------------------------
    // GET /api/auth/me
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_Authenticated_ReturnsUser() throws Exception {
        UserDTO userDTO = new UserDTO();
        userDTO.setId(1L);
        userDTO.setEmail("agent@kemper.com");
        userDTO.setFirstName("Test");
        userDTO.setLastName("Agent");
        userDTO.setRole(User.Role.AGENT);

        when(authService.getCurrentUser()).thenReturn(userDTO);

        mockMvc.perform(get("/api/auth/me"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.email").value("agent@kemper.com"));
    }

    @Test
    public void getCurrentUser_NotAuthenticated_ReturnsError() throws Exception {
        when(authService.getCurrentUser()).thenReturn(null);

        mockMvc.perform(get("/api/auth/me"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.message").value("Not authenticated"));
    }
}
