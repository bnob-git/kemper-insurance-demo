package com.kemper.insurance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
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

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
 * LEGACY: JUnit 4 + standalone MockMvc — see PolicyControllerTest for migration notes.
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
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
        objectMapper = new ObjectMapper();

        testUserDTO = new UserDTO();
        testUserDTO.setId(3L);
        testUserDTO.setEmail("sarah.johnson@email.com");
        testUserDTO.setFirstName("Sarah");
        testUserDTO.setLastName("Johnson");
        testUserDTO.setRole(User.Role.CUSTOMER);
        testUserDTO.setActive(true);
    }

    // --------------------------------------------------------
    // GET /api/users
    // --------------------------------------------------------

    @Test
    public void getAllUsers_ReturnsListOfUsers() throws Exception {
        when(userService.getAllUsers()).thenReturn(Arrays.asList(testUserDTO));

        mockMvc.perform(get("/api/users").contentType(MediaType.APPLICATION_JSON))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data", hasSize(1)))
               .andExpect(jsonPath("$.data[0].email", is("sarah.johnson@email.com")))
               .andExpect(jsonPath("$.data[0].role", is("CUSTOMER")))
               // The password field must never be serialised back to clients
               .andExpect(jsonPath("$.data[0].password", is(nullValue())));

        verify(userService, times(1)).getAllUsers();
    }

    @Test
    public void getAllUsers_WhenNoUsers_ReturnsEmptyList() throws Exception {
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
        when(userService.getUserById(3L)).thenReturn(testUserDTO);

        mockMvc.perform(get("/api/users/3"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.id", is(3)))
               .andExpect(jsonPath("$.data.fullName", is("Sarah Johnson")));

        verify(userService, times(1)).getUserById(3L);
    }

    @Test
    public void getUserById_WhenNotFound_Returns404() throws Exception {
        when(userService.getUserById(99L))
            .thenThrow(new ResourceNotFoundException("User", "id", 99L));

        // ResourceNotFoundException is annotated @ResponseStatus(NOT_FOUND)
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
        request.setPassword("Str0ngPass");
        request.setFirstName("New");
        request.setLastName("Agent");
        request.setRole(User.Role.AGENT);

        UserDTO created = new UserDTO();
        created.setId(10L);
        created.setEmail("new.agent@kemper.com");
        created.setFirstName("New");
        created.setLastName("Agent");
        created.setRole(User.Role.AGENT);
        created.setActive(true);

        when(userService.createUser(any(UserDTO.class))).thenReturn(created);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.message", is("User created")))
               .andExpect(jsonPath("$.data.id", is(10)));

        verify(userService, times(1)).createUser(any(UserDTO.class));
    }

    @Test
    public void createUser_WithInvalidPayload_Returns400() throws Exception {
        // Missing required fields (email/firstName/lastName/role) trips bean validation
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
               .andExpect(status().isBadRequest());

        verify(userService, times(0)).createUser(any(UserDTO.class));
    }

    @Test(expected = Exception.class)
    public void createUser_WithDuplicateEmail_PropagatesIllegalArgumentException() throws Exception {
        UserDTO request = new UserDTO();
        request.setEmail("sarah.johnson@email.com");
        request.setPassword("Str0ngPass");
        request.setFirstName("Sarah");
        request.setLastName("Johnson");
        request.setRole(User.Role.CUSTOMER);

        when(userService.createUser(any(UserDTO.class)))
            .thenThrow(new IllegalArgumentException("Email already registered"));

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }
}
