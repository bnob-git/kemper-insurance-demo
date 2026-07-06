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
 * LEGACY: JUnit 4 + standalone MockMvc (no security filter chain, so
 * @PreAuthorize is not enforced here). See PolicyControllerTest for notes.
 */
@RunWith(MockitoJUnitRunner.class)
public class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private UserDTO testUser;

    @Before
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
        objectMapper = new ObjectMapper();

        testUser = new UserDTO();
        testUser.setId(3L);
        testUser.setEmail("sarah.johnson@email.com");
        testUser.setFirstName("Sarah");
        testUser.setLastName("Johnson");
        testUser.setRole(User.Role.CUSTOMER);
        testUser.setActive(true);
    }

    // --------------------------------------------------------
    // GET /api/users
    // --------------------------------------------------------

    @Test
    public void getAllUsers_ReturnsListOfUsers() throws Exception {
        when(userService.getAllUsers()).thenReturn(Arrays.asList(testUser));

        mockMvc.perform(get("/api/users"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data", hasSize(1)))
               .andExpect(jsonPath("$.data[0].email", is("sarah.johnson@email.com")));

        verify(userService, times(1)).getAllUsers();
    }

    // --------------------------------------------------------
    // GET /api/users/{id}
    // --------------------------------------------------------

    @Test
    public void getUserById_WhenExists_ReturnsUser() throws Exception {
        when(userService.getUserById(3L)).thenReturn(testUser);

        mockMvc.perform(get("/api/users/3"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.id", is(3)))
               .andExpect(jsonPath("$.data.firstName", is("Sarah")));
    }

    @Test
    public void getUserById_WhenMissing_Returns404() throws Exception {
        when(userService.getUserById(99L))
            .thenThrow(new ResourceNotFoundException("User", "id", 99L));

        // @ResponseStatus(NOT_FOUND) on the exception drives the 404 in standalone MockMvc
        mockMvc.perform(get("/api/users/99"))
               .andExpect(status().isNotFound());
    }

    // --------------------------------------------------------
    // POST /api/users
    // --------------------------------------------------------

    @Test
    public void createUser_WithValidInput_Returns201() throws Exception {
        UserDTO request = new UserDTO();
        request.setEmail("new.user@email.com");
        request.setPassword("Str0ngPass");
        request.setFirstName("New");
        request.setLastName("User");
        request.setRole(User.Role.AGENT);

        UserDTO created = new UserDTO();
        created.setId(10L);
        created.setEmail("new.user@email.com");
        created.setRole(User.Role.AGENT);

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
}
