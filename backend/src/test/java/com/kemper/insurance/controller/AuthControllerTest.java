package com.kemper.insurance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kemper.insurance.model.dto.ApiResponseDTO;
import com.kemper.insurance.model.dto.LoginRequestDTO;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.service.AuthService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for AuthController using standalone MockMvc (no Spring context).
 *
 * LEGACY: JUnit 4 + MockMvcBuilders.standaloneSetup.
 * Migration: JUnit 5 + @WebMvcTest with @MockBean.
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
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                                 .setValidator(validator)
                                 .build();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    // --------------------------------------------------------
    // POST /api/auth/login
    // --------------------------------------------------------

    @Test
    public void login_WithValidCredentials_Returns200WithToken() throws Exception {
        Map<String, Object> tokenData = new LinkedHashMap<>();
        tokenData.put("token", "jwt-token-value");
        tokenData.put("tokenType", "Bearer");
        tokenData.put("expiresIn", 86400);
        when(authService.login(any(LoginRequestDTO.class))).thenReturn(tokenData);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new LoginRequestDTO("agent@kemper.com", "secret123"))))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.message", is("Login successful")))
               .andExpect(jsonPath("$.data.token", is("jwt-token-value")))
               .andExpect(jsonPath("$.data.tokenType", is("Bearer")));

        ArgumentCaptor<LoginRequestDTO> captor = ArgumentCaptor.forClass(LoginRequestDTO.class);
        verify(authService).login(captor.capture());
        assertEquals("agent@kemper.com", captor.getValue().getEmail());
    }

    @Test
    public void login_WithBlankEmail_Returns400AndSkipsService() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequestDTO("", "secret123"))))
               .andExpect(status().isBadRequest());

        verify(authService, never()).login(any(LoginRequestDTO.class));
    }

    @Test
    public void login_WithMalformedEmail_Returns400() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequestDTO("nope", "secret123"))))
               .andExpect(status().isBadRequest());
    }

    @Test
    public void login_WithMissingPassword_Returns400() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"agent@kemper.com\"}"))
               .andExpect(status().isBadRequest());
    }

    @Test(expected = Exception.class)
    public void login_WhenServiceRejectsCredentials_PropagatesToExceptionHandler() throws Exception {
        when(authService.login(any(LoginRequestDTO.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        // No @ControllerAdvice registered in standalone setup, so the exception surfaces here.
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new LoginRequestDTO("agent@kemper.com", "wrong-password"))));
    }

    // --------------------------------------------------------
    // POST /api/auth/logout
    // --------------------------------------------------------

    // NOTE: the @AuthenticationPrincipal argument resolver is not registered in standalone
    // MockMvc, so the logout branches are exercised by calling the controller directly.

    @Test
    public void logout_WithoutPrincipal_Returns200AndSkipsService() {
        ResponseEntity<ApiResponseDTO<Void>> response = authController.logout(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Logged out successfully", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        verify(authService, never()).logout(any(String.class));
    }

    @Test
    public void logout_WithPrincipal_DelegatesToServiceWithUsername() {
        UserDetails principal = mock(UserDetails.class);
        when(principal.getUsername()).thenReturn("agent@kemper.com");

        ResponseEntity<ApiResponseDTO<Void>> response = authController.logout(principal);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(authService).logout("agent@kemper.com");
    }

    // --------------------------------------------------------
    // GET /api/auth/me
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_WhenAuthenticated_ReturnsProfile() throws Exception {
        UserDTO dto = new UserDTO();
        dto.setId(1L);
        dto.setEmail("agent@kemper.com");
        dto.setFirstName("Dana");
        dto.setLastName("Reed");
        dto.setRole(User.Role.AGENT);
        dto.setActive(true);
        when(authService.getCurrentUser()).thenReturn(dto);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/auth/me"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.email", is("agent@kemper.com")))
               .andExpect(jsonPath("$.data.role", is("AGENT")))
               .andExpect(jsonPath("$.data.password", is(nullValue())));
    }

    @Test
    public void getCurrentUser_WhenNotAuthenticated_Returns200WithErrorPayload() throws Exception {
        when(authService.getCurrentUser()).thenReturn(null);

        // LEGACY: unauthenticated response uses HTTP 200 with success=false.
        // Migration: return 401 Unauthorized.
        mockMvc.perform(get("/api/auth/me"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(false)))
               .andExpect(jsonPath("$.message", is("Not authenticated")));
    }
}
