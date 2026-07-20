package com.kemper.insurance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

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
 * Unit tests for {@link UserController} using standalone MockMvc.
 *
 * NOTE: Method-level @PreAuthorize is not enforced in standalone MockMvc — these
 * tests focus on request/response wiring, not authorization (which is covered by
 * the security integration layer).
 *
 * LEGACY: JUnit 4 + Mockito.
 */
@RunWith(MockitoJUnitRunner.class)
public class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Before
    public void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                                 .setValidator(validator)
                                 .build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    private UserDTO sampleDto() {
        UserDTO dto = new UserDTO();
        dto.setId(3L);
        dto.setEmail("sarah.johnson@email.com");
        dto.setFirstName("Sarah");
        dto.setLastName("Johnson");
        dto.setRole(User.Role.CUSTOMER);
        dto.setActive(true);
        return dto;
    }

    // --------------------------------------------------------
    // GET /api/users
    // --------------------------------------------------------

    @Test
    public void getAllUsers_ReturnsList() throws Exception {
        when(userService.getAllUsers()).thenReturn(Arrays.asList(sampleDto()));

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
    public void getUserById_ReturnsUser() throws Exception {
        when(userService.getUserById(3L)).thenReturn(sampleDto());

        mockMvc.perform(get("/api/users/3"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data.firstName", is("Sarah")))
               .andExpect(jsonPath("$.data.role", is("CUSTOMER")));
    }

    // --------------------------------------------------------
    // POST /api/users
    // --------------------------------------------------------

    @Test
    public void createUser_WithValidInput_Returns201() throws Exception {
        UserDTO request = new UserDTO();
        request.setEmail("new.agent@kemper.com");
        request.setPassword("Str0ngPass");
        request.setFirstName("New");
        request.setLastName("Agent");
        request.setRole(User.Role.AGENT);

        UserDTO created = new UserDTO();
        created.setId(10L);
        created.setEmail("new.agent@kemper.com");
        created.setRole(User.Role.AGENT);
        when(userService.createUser(any(UserDTO.class))).thenReturn(created);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.email", is("new.agent@kemper.com")));

        verify(userService, times(1)).createUser(any(UserDTO.class));
    }

    @Test
    public void createUser_WithMissingRequiredFields_Returns400() throws Exception {
        // Missing email, firstName, lastName, role
        UserDTO invalid = new UserDTO();
        invalid.setPassword("Str0ngPass");

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalid)))
               .andExpect(status().isBadRequest());
    }
}
