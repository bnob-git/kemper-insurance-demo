package com.kemper.insurance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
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
 * LEGACY: JUnit 4 + MockMvc standalone setup.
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
            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
            .build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    // --------------------------------------------------------
    // POST /api/auth/login
    // --------------------------------------------------------

    @Test
    public void login_WithValidPayload_Returns200WithToken() throws Exception {
        LoginRequestDTO request = new LoginRequestDTO("user@kemper.com", "Password1");

        UserDTO userDTO = new UserDTO();
        userDTO.setId(1L);
        userDTO.setEmail("user@kemper.com");
        userDTO.setRole(User.Role.AGENT);

        Map<String, Object> tokenPayload = new HashMap<>();
        tokenPayload.put("token", "generated.jwt.token");
        tokenPayload.put("tokenType", "Bearer");
        tokenPayload.put("expiresIn", 86400);
        tokenPayload.put("user", userDTO);

        when(authService.login(any(LoginRequestDTO.class))).thenReturn(tokenPayload);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.message", is("Login successful")))
               .andExpect(jsonPath("$.data.token",      is("generated.jwt.token")))
               .andExpect(jsonPath("$.data.tokenType",  is("Bearer")))
               .andExpect(jsonPath("$.data.expiresIn",  is(86400)))
               .andExpect(jsonPath("$.data.user.email", is("user@kemper.com")));

        verify(authService, times(1)).login(any(LoginRequestDTO.class));
    }

    // --------------------------------------------------------
    // POST /api/auth/logout
    // --------------------------------------------------------

    @Test
    public void logout_WithoutPrincipal_StillReturns200() throws Exception {
        // standaloneSetup doesn't bind @AuthenticationPrincipal -- principal is null
        mockMvc.perform(post("/api/auth/logout"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.message", is("Logged out successfully")));
    }

    @Test
    public void logout_WithPrincipal_DelegatesToService() {
        UserDetails userDetails = org.mockito.Mockito.mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn("user@kemper.com");

        authController.logout(userDetails);

        verify(authService).logout("user@kemper.com");
    }

    // --------------------------------------------------------
    // GET /api/auth/me
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_WhenAuthenticated_ReturnsUserDTO() throws Exception {
        UserDTO userDTO = new UserDTO();
        userDTO.setId(1L);
        userDTO.setEmail("user@kemper.com");
        userDTO.setFirstName("Sample");
        userDTO.setLastName("User");
        userDTO.setRole(User.Role.AGENT);
        when(authService.getCurrentUser()).thenReturn(userDTO);

        mockMvc.perform(get("/api/auth/me"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.email", is("user@kemper.com")))
               .andExpect(jsonPath("$.data.role",  is("AGENT")));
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
