package com.kemper.insurance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for {@link UserController}.
 *
 * LEGACY: JUnit 4 + MockMvc standalone setup. @PreAuthorize is NOT evaluated
 * in standalone MockMvc, so we only verify the controller delegates to the service.
 */
@RunWith(MockitoJUnitRunner.class)
public class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private UserDTO sampleUser;

    @Before
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        sampleUser = new UserDTO();
        sampleUser.setId(1L);
        sampleUser.setEmail("user@kemper.com");
        sampleUser.setFirstName("Sample");
        sampleUser.setLastName("User");
        sampleUser.setRole(User.Role.AGENT);
        sampleUser.setActive(true);
    }

    // --------------------------------------------------------
    // GET /api/users
    // --------------------------------------------------------

    @Test
    public void getAllUsers_ReturnsListOfUsers() throws Exception {
        when(userService.getAllUsers()).thenReturn(Arrays.asList(sampleUser));

        mockMvc.perform(get("/api/users"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data", hasSize(1)))
               .andExpect(jsonPath("$.data[0].email", is("user@kemper.com")))
               .andExpect(jsonPath("$.data[0].role",  is("AGENT")));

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
        when(userService.getUserById(1L)).thenReturn(sampleUser);

        mockMvc.perform(get("/api/users/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.id",    is(1)))
               .andExpect(jsonPath("$.data.email", is("user@kemper.com")));
    }

    @Test
    public void getUserById_WhenNotFound_Returns404() throws Exception {
        when(userService.getUserById(99L))
            .thenThrow(new ResourceNotFoundException("User", "id", 99L));

        mockMvc.perform(get("/api/users/99"))
               .andExpect(status().isNotFound());
    }

    // --------------------------------------------------------
    // POST /api/users
    // --------------------------------------------------------

    @Test
    public void createUser_WithValidInput_Returns201() throws Exception {
        UserDTO createRequest = new UserDTO();
        createRequest.setEmail("new@kemper.com");
        createRequest.setPassword("Password1");
        createRequest.setFirstName("New");
        createRequest.setLastName("User");
        createRequest.setRole(User.Role.CUSTOMER);

        UserDTO created = new UserDTO();
        created.setId(7L);
        created.setEmail("new@kemper.com");
        created.setRole(User.Role.CUSTOMER);

        when(userService.createUser(any(UserDTO.class))).thenReturn(created);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.message", is("User created")))
               .andExpect(jsonPath("$.data.id",    is(7)))
               .andExpect(jsonPath("$.data.email", is("new@kemper.com")));

        verify(userService, times(1)).createUser(any(UserDTO.class));
    }
}
