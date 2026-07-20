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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for {@link AuthController} using standalone MockMvc.
 *
 * LEGACY: JUnit 4 + Mockito.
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
                                 .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                                 .build();
        objectMapper = new ObjectMapper();
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // --------------------------------------------------------
    // POST /api/auth/login
    // --------------------------------------------------------

    @Test
    public void login_WithValidCredentials_ReturnsToken() throws Exception {
        Map<String, Object> tokenData = new HashMap<>();
        tokenData.put("token", "jwt-value");
        tokenData.put("tokenType", "Bearer");
        when(authService.login(any(LoginRequestDTO.class))).thenReturn(tokenData);

        LoginRequestDTO request = new LoginRequestDTO("agent@kemper.com", "secret");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.message", is("Login successful")))
               .andExpect(jsonPath("$.data.token", is("jwt-value")));

        verify(authService, times(1)).login(any(LoginRequestDTO.class));
    }

    @Test
    public void login_WithInvalidBody_Returns400() throws Exception {
        LoginRequestDTO invalid = new LoginRequestDTO("not-an-email", "");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalid)))
               .andExpect(status().isBadRequest());
    }

    // --------------------------------------------------------
    // POST /api/auth/logout
    // --------------------------------------------------------

    @Test
    public void logout_WithAuthenticatedUser_DelegatesToService() throws Exception {
        UserDetails principal = mock(UserDetails.class);
        when(principal.getUsername()).thenReturn("agent@kemper.com");
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(principal);
        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);

        mockMvc.perform(post("/api/auth/logout"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.message", is("Logged out successfully")));

        verify(authService, times(1)).logout("agent@kemper.com");
    }

    @Test
    public void logout_WithoutPrincipal_StillReturnsOk() throws Exception {
        SecurityContextHolder.clearContext();

        mockMvc.perform(post("/api/auth/logout"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)));
    }

    // --------------------------------------------------------
    // GET /api/auth/me
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_WhenAuthenticated_ReturnsProfile() throws Exception {
        UserDTO dto = new UserDTO();
        dto.setEmail("agent@kemper.com");
        dto.setRole(User.Role.AGENT);
        when(authService.getCurrentUser()).thenReturn(dto);

        mockMvc.perform(get("/api/auth/me"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.email", is("agent@kemper.com")));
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
