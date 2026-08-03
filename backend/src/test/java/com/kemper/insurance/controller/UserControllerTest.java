package com.kemper.insurance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kemper.insurance.exception.GlobalExceptionHandler;
import com.kemper.insurance.exception.ResourceNotFoundException;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.service.UserService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.Collections;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for UserController.
 *
 * LEGACY: JUnit 4 + standalone MockMvc with GlobalExceptionHandler registered manually
 * so error mappings are exercised. Method security (@PreAuthorize) is NOT evaluated in
 * standalone setup, so these tests cover routing, payload mapping and status codes only.
 * Migration: @WebMvcTest + @WithMockUser(roles = "ADMIN") to also assert authorisation.
 */
@RunWith(MockitoJUnitRunner.class)
public class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private UserDTO testUserDTO;

    @Before
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                                 .setControllerAdvice(new GlobalExceptionHandler())
                                 .build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        testUserDTO = new UserDTO();
        testUserDTO.setId(7L);
        testUserDTO.setEmail("j.martinez@kemper.com");
        testUserDTO.setFirstName("Jose");
        testUserDTO.setLastName("Martinez");
        testUserDTO.setAgentCode("AG-1042");
        testUserDTO.setRole(User.Role.AGENT);
        testUserDTO.setActive(true);
    }

    // --------------------------------------------------------
    // GET /api/users
    // --------------------------------------------------------

    @Test
    public void getAllUsers_ReturnsUserList() throws Exception {
        when(userService.getAllUsers()).thenReturn(Arrays.asList(testUserDTO));

        mockMvc.perform(get("/api/users").contentType(MediaType.APPLICATION_JSON))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data", hasSize(1)))
               .andExpect(jsonPath("$.data[0].email", is("j.martinez@kemper.com")))
               .andExpect(jsonPath("$.data[0].role", is("AGENT")))
               .andExpect(jsonPath("$.data[0].password").doesNotExist());

        verify(userService, times(1)).getAllUsers();
    }

    @Test
    public void getAllUsers_WhenEmpty_ReturnsEmptyList() throws Exception {
        when(userService.getAllUsers()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/users"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data", hasSize(0)));
    }

    // --------------------------------------------------------
    // GET /api/users/{id}
    // --------------------------------------------------------

    @Test
    public void getUserById_WhenExists_ReturnsUser() throws Exception {
        when(userService.getUserById(7L)).thenReturn(testUserDTO);

        mockMvc.perform(get("/api/users/7"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.id", is(7)))
               .andExpect(jsonPath("$.data.fullName", is("Jose Martinez")))
               .andExpect(jsonPath("$.data.agentCode", is("AG-1042")));
    }

    @Test
    public void getUserById_WhenNotExists_Returns404() throws Exception {
        when(userService.getUserById(99L))
            .thenThrow(new ResourceNotFoundException("User", "id", 99L));

        mockMvc.perform(get("/api/users/99"))
               .andExpect(status().isNotFound());
    }

    // --------------------------------------------------------
    // POST /api/users
    // --------------------------------------------------------

    @Test
    public void createUser_WithValidPayload_Returns201() throws Exception {
        UserDTO request = new UserDTO();
        request.setEmail("new.agent@kemper.com");
        request.setPassword("Password1");
        request.setFirstName("New");
        request.setLastName("Agent");
        request.setRole(User.Role.AGENT);

        UserDTO created = new UserDTO();
        created.setId(20L);
        created.setEmail("new.agent@kemper.com");
        created.setRole(User.Role.AGENT);
        when(userService.createUser(any(UserDTO.class))).thenReturn(created);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.message", is("User created")))
               .andExpect(jsonPath("$.data.id", is(20)))
               .andExpect(jsonPath("$.data.email", is("new.agent@kemper.com")));

        ArgumentCaptor<UserDTO> captor = ArgumentCaptor.forClass(UserDTO.class);
        verify(userService).createUser(captor.capture());
        assertEquals("new.agent@kemper.com", captor.getValue().getEmail());
        assertEquals("Password1", captor.getValue().getPassword());
    }

    @Test
    public void createUser_WithInvalidPayload_Returns400AndDoesNotCallService() throws Exception {
        UserDTO request = new UserDTO();
        request.setEmail("not-an-email");
        request.setPassword("short");

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.success", is(false)))
               .andExpect(jsonPath("$.message", is("Validation failed")));

        verify(userService, never()).createUser(any(UserDTO.class));
    }

    @Test
    public void createUser_WhenEmailAlreadyUsed_Returns400() throws Exception {
        UserDTO request = new UserDTO();
        request.setEmail("j.martinez@kemper.com");
        request.setPassword("Password1");
        request.setFirstName("Jose");
        request.setLastName("Martinez");
        request.setRole(User.Role.AGENT);
        when(userService.createUser(any(UserDTO.class)))
            .thenThrow(new IllegalArgumentException("Email already in use: j.martinez@kemper.com"));

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.message", is("Email already in use: j.martinez@kemper.com")));
    }

    @Test
    public void createUser_WithMalformedJson_Returns400() throws Exception {
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":"))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.message", is("Malformed request body")));

        verify(userService, never()).createUser(any(UserDTO.class));
    }
}
