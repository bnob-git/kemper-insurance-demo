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
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    // --------------------------------------------------------
    // POST /api/auth/login
    // --------------------------------------------------------

    @Test
    public void login_ValidCredentials_ReturnsOkWithToken() throws Exception {
        Map<String, Object> tokenData = new HashMap<>();
        tokenData.put("token", "jwt-token");
        tokenData.put("tokenType", "Bearer");
        tokenData.put("expiresIn", 86400);

        when(authService.login(any(LoginRequestDTO.class))).thenReturn(tokenData);

        LoginRequestDTO request = new LoginRequestDTO("agent@kemper.com", "Password1");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.token", is("jwt-token")));
    }

    // --------------------------------------------------------
    // POST /api/auth/logout
    // --------------------------------------------------------

    @Test
    public void logout_WithoutPrincipal_ReturnsOk() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.message", is("Logged out successfully")));
    }

    // --------------------------------------------------------
    // GET /api/auth/me
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_WhenAuthenticated_ReturnsUser() throws Exception {
        UserDTO userDTO = new UserDTO();
        userDTO.setId(1L);
        userDTO.setEmail("agent@kemper.com");
        userDTO.setFirstName("Jane");
        userDTO.setLastName("Doe");
        userDTO.setRole(User.Role.AGENT);

        when(authService.getCurrentUser()).thenReturn(userDTO);

        mockMvc.perform(get("/api/auth/me"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.email", is("agent@kemper.com")));
    }

    @Test
    public void getCurrentUser_WhenNotAuthenticated_ReturnsError() throws Exception {
        when(authService.getCurrentUser()).thenReturn(null);

        mockMvc.perform(get("/api/auth/me"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(false)))
               .andExpect(jsonPath("$.message", is("Not authenticated")));
    }
}
