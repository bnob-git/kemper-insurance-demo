package com.kemper.insurance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kemper.insurance.exception.GlobalExceptionHandler;
import com.kemper.insurance.exception.ResourceNotFoundException;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.service.UserService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for UserController.
 *
 * LEGACY: standalone MockMvc setup — @PreAuthorize role checks are NOT exercised
 * because no security filter chain / method security interceptor is present.
 * Migration: @WebMvcTest + @WithMockUser to assert role enforcement.
 */
@RunWith(MockitoJUnitRunner.class)
public class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private UserDTO agentDTO;

    @Before
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
        objectMapper = new ObjectMapper();

        User agent = new User("agent@kemper.com", "hashed", "Alice", "Adams", User.Role.AGENT);
        agent.setId(1L);
        agent.setAgentCode("AG-1042");
        agentDTO = UserDTO.fromEntity(agent);
    }

    // --------------------------------------------------------
    // GET /api/users
    // --------------------------------------------------------

    @Test
    public void testGetAllUsers() throws Exception {
        User customer = new User("cust@kemper.com", "hashed", "Bob", "Brown", User.Role.CUSTOMER);
        customer.setId(2L);
        List<UserDTO> users = Arrays.asList(agentDTO, UserDTO.fromEntity(customer));
        when(userService.getAllUsers()).thenReturn(users);

        mockMvc.perform(get("/api/users"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data", hasSize(2)))
            .andExpect(jsonPath("$.data[0].email", is("agent@kemper.com")))
            .andExpect(jsonPath("$.data[1].role", is("CUSTOMER")));
    }

    @Test
    public void testGetAllUsersEmpty() throws Exception {
        when(userService.getAllUsers()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/users"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data", hasSize(0)));
    }

    // --------------------------------------------------------
    // GET /api/users/{id}
    // --------------------------------------------------------

    @Test
    public void testGetUserById() throws Exception {
        when(userService.getUserById(1L)).thenReturn(agentDTO);

        mockMvc.perform(get("/api/users/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.id", is(1)))
            .andExpect(jsonPath("$.data.agentCode", is("AG-1042")));
    }

    @Test
    public void testGetUserByIdNotFoundReturns404() throws Exception {
        when(userService.getUserById(99L))
            .thenThrow(new ResourceNotFoundException("User", "id", 99L));

        mockMvc.perform(get("/api/users/99"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.success", is(false)))
            .andExpect(jsonPath("$.statusCode", is(404)));
    }

    @Test
    public void testGetUserByIdNeverExposesPassword() throws Exception {
        when(userService.getUserById(1L)).thenReturn(agentDTO);

        mockMvc.perform(get("/api/users/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    // --------------------------------------------------------
    // POST /api/users
    // --------------------------------------------------------

    @Test
    public void testCreateUserReturns201() throws Exception {
        UserDTO request = new UserDTO();
        request.setEmail("new@kemper.com");
        request.setPassword("Str0ngPass");
        request.setFirstName("New");
        request.setLastName("User");
        request.setRole(User.Role.CUSTOMER);
        when(userService.createUser(any(UserDTO.class))).thenReturn(agentDTO);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.message", is("User created")));
    }

    @Test
    public void testCreateUserValidationFailureReturns400() throws Exception {
        UserDTO invalid = new UserDTO();
        invalid.setEmail("not-an-email");
        invalid.setPassword("short");

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalid)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success", is(false)))
            .andExpect(jsonPath("$.message", is("Validation failed")));

        verify(userService, never()).createUser(any(UserDTO.class));
    }

    @Test
    public void testCreateUserDuplicateEmailReturns400() throws Exception {
        UserDTO request = new UserDTO();
        request.setEmail("agent@kemper.com");
        request.setPassword("Str0ngPass");
        request.setFirstName("Alice");
        request.setLastName("Adams");
        request.setRole(User.Role.AGENT);
        when(userService.createUser(any(UserDTO.class)))
            .thenThrow(new IllegalArgumentException("Email already in use: agent@kemper.com"));

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", is("Email already in use: agent@kemper.com")));
    }

    @Test
    public void testCreateUserMalformedJsonReturns400() throws Exception {
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", is("Malformed request body")));
    }
}
