package com.kemper.insurance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kemper.insurance.exception.GlobalExceptionHandler;
import com.kemper.insurance.model.dto.LoginRequestDTO;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.service.AuthService;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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
 * LEGACY: JUnit 4 + standalone MockMvc (no security filter chain); GlobalExceptionHandler
 * is registered manually so error mappings are exercised.
 * Migration: @WebMvcTest(AuthController.class) + @WithMockUser on JUnit 5.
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
                                 .setControllerAdvice(new GlobalExceptionHandler())
                                 .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                                 .build();
        SecurityContextHolder.clearContext();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticate(String email) {
        UserDetails principal = org.springframework.security.core.userdetails.User.builder()
            .username(email)
            .password("$2a$10$hash")
            .authorities(AuthorityUtils.createAuthorityList("ROLE_AGENT"))
            .build();
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    private Map<String, Object> tokenPayload() {
        UserDTO user = new UserDTO();
        user.setId(7L);
        user.setEmail("j.martinez@kemper.com");
        user.setFirstName("Jose");
        user.setLastName("Martinez");
        user.setRole(User.Role.AGENT);

        Map<String, Object> payload = new HashMap<>();
        payload.put("token", "jwt-token");
        payload.put("tokenType", "Bearer");
        payload.put("expiresIn", 86400);
        payload.put("user", user);
        return payload;
    }

    // --------------------------------------------------------
    // POST /api/auth/login
    // --------------------------------------------------------

    @Test
    public void login_WithValidCredentials_Returns200WithToken() throws Exception {
        when(authService.login(any(LoginRequestDTO.class))).thenReturn(tokenPayload());

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new LoginRequestDTO("j.martinez@kemper.com", "Password1"))))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.message", is("Login successful")))
               .andExpect(jsonPath("$.data.token", is("jwt-token")))
               .andExpect(jsonPath("$.data.tokenType", is("Bearer")))
               .andExpect(jsonPath("$.data.expiresIn", is(86400)))
               .andExpect(jsonPath("$.data.user.email", is("j.martinez@kemper.com")));
    }

    @Test
    public void login_PassesSubmittedCredentialsToService() throws Exception {
        when(authService.login(any(LoginRequestDTO.class))).thenReturn(tokenPayload());

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new LoginRequestDTO("j.martinez@kemper.com", "Password1"))))
               .andExpect(status().isOk());

        ArgumentCaptor<LoginRequestDTO> captor = ArgumentCaptor.forClass(LoginRequestDTO.class);
        verify(authService).login(captor.capture());
        assertEquals("j.martinez@kemper.com", captor.getValue().getEmail());
        assertEquals("Password1", captor.getValue().getPassword());
    }

    @Test
    public void login_WithInvalidCredentials_Returns401() throws Exception {
        when(authService.login(any(LoginRequestDTO.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new LoginRequestDTO("j.martinez@kemper.com", "wrong"))))
               .andExpect(status().isUnauthorized())
               .andExpect(jsonPath("$.success", is(false)))
               .andExpect(jsonPath("$.message", is("Invalid email or password")));
    }

    @Test
    public void login_WithInvalidPayload_Returns400AndDoesNotCallService() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"not-an-email\",\"password\":\"\"}"))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.message", is("Validation failed")));

        verify(authService, never()).login(any(LoginRequestDTO.class));
    }

    @Test
    public void login_WithMalformedJson_Returns400() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{"))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.message", is("Malformed request body")));

        verify(authService, never()).login(any(LoginRequestDTO.class));
    }

    // --------------------------------------------------------
    // POST /api/auth/logout
    // --------------------------------------------------------

    @Test
    public void logout_WithPrincipal_Returns200AndDelegatesToService() throws Exception {
        authenticate("j.martinez@kemper.com");

        mockMvc.perform(post("/api/auth/logout"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.message", is("Logged out successfully")))
               .andExpect(jsonPath("$.data").doesNotExist());

        verify(authService, times(1)).logout("j.martinez@kemper.com");
    }

    @Test
    public void logout_WithoutPrincipal_Returns200AndSkipsService() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.message", is("Logged out successfully")));

        verify(authService, never()).logout(anyString());
    }

    // --------------------------------------------------------
    // GET /api/auth/me
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_WhenAuthenticated_ReturnsProfile() throws Exception {
        UserDTO user = new UserDTO();
        user.setId(7L);
        user.setEmail("j.martinez@kemper.com");
        user.setFirstName("Jose");
        user.setLastName("Martinez");
        user.setRole(User.Role.AGENT);
        when(authService.getCurrentUser()).thenReturn(user);

        mockMvc.perform(get("/api/auth/me"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.id", is(7)))
               .andExpect(jsonPath("$.data.email", is("j.martinez@kemper.com")))
               .andExpect(jsonPath("$.data.role", is("AGENT")))
               .andExpect(jsonPath("$.data.password").doesNotExist());

        verify(authService, times(1)).getCurrentUser();
    }

    @Test
    public void getCurrentUser_WhenUnauthenticated_Returns200WithErrorEnvelope() throws Exception {
        when(authService.getCurrentUser()).thenReturn(null);

        mockMvc.perform(get("/api/auth/me"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(false)))
               .andExpect(jsonPath("$.message", is("Not authenticated")))
               .andExpect(jsonPath("$.data").doesNotExist());
    }
}
