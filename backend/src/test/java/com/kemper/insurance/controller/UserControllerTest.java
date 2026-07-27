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
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.Arrays;
import java.util.Collections;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for UserController using standalone MockMvc.
 *
 * NOTE: @PreAuthorize is not evaluated in standalone MockMvc (no security filter chain),
 * so these tests cover request mapping, validation and payload shape only.
 *
 * LEGACY: JUnit 4 + standaloneSetup — Migration: JUnit 5 + @WebMvcTest + @WithMockUser.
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
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                                 .setValidator(validator)
                                 .build();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        testUserDTO = new UserDTO();
        testUserDTO.setId(1L);
        testUserDTO.setEmail("agent@kemper.com");
        testUserDTO.setFirstName("Dana");
        testUserDTO.setLastName("Reed");
        testUserDTO.setRole(User.Role.AGENT);
        testUserDTO.setAgentCode("AG-1042");
        testUserDTO.setActive(true);
    }

    // --------------------------------------------------------
    // GET /api/users
    // --------------------------------------------------------

    @Test
    public void getAllUsers_Returns200WithUserList() throws Exception {
        UserDTO customer = new UserDTO();
        customer.setId(2L);
        customer.setEmail("cust@kemper.com");
        customer.setFirstName("Sam");
        customer.setLastName("Lee");
        customer.setRole(User.Role.CUSTOMER);
        when(userService.getAllUsers()).thenReturn(Arrays.asList(testUserDTO, customer));

        mockMvc.perform(get("/api/users"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data", hasSize(2)))
               .andExpect(jsonPath("$.data[0].email", is("agent@kemper.com")))
               .andExpect(jsonPath("$.data[1].role", is("CUSTOMER")))
               .andExpect(jsonPath("$.data[0].password", is(nullValue())));
    }

    @Test
    public void getAllUsers_WhenNoUsers_ReturnsEmptyArray() throws Exception {
        when(userService.getAllUsers()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/users"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data", hasSize(0)));
    }

    // --------------------------------------------------------
    // GET /api/users/{id}
    // --------------------------------------------------------

    @Test
    public void getUserById_WhenFound_Returns200WithUser() throws Exception {
        when(userService.getUserById(1L)).thenReturn(testUserDTO);

        mockMvc.perform(get("/api/users/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data.id", is(1)))
               .andExpect(jsonPath("$.data.agentCode", is("AG-1042")))
               .andExpect(jsonPath("$.data.fullName", is("Dana Reed")));
    }

    @Test
    public void getUserById_WhenMissing_Returns404() throws Exception {
        when(userService.getUserById(99L))
            .thenThrow(new ResourceNotFoundException("User", "id", 99L));

        // GlobalExceptionHandler is not registered in standalone setup; the 404 comes from
        // the exception's @ResponseStatus. Response body mapping is covered by
        // GlobalExceptionHandlerTest.
        mockMvc.perform(get("/api/users/99"))
               .andExpect(status().isNotFound());
    }

    // --------------------------------------------------------
    // POST /api/users
    // --------------------------------------------------------

    @Test
    public void createUser_WithValidPayload_Returns201() throws Exception {
        UserDTO request = buildCreateRequest();
        when(userService.createUser(any(UserDTO.class))).thenReturn(testUserDTO);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.message", is("User created")))
               .andExpect(jsonPath("$.data.email", is("agent@kemper.com")));

        ArgumentCaptor<UserDTO> captor = ArgumentCaptor.forClass(UserDTO.class);
        verify(userService).createUser(captor.capture());
        assertEquals("new.agent@kemper.com", captor.getValue().getEmail());
        assertEquals("Str0ngPass", captor.getValue().getPassword());
    }

    @Test
    public void createUser_WithMissingRequiredFields_Returns400() throws Exception {
        UserDTO request = new UserDTO();
        request.setEmail("new.agent@kemper.com");

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isBadRequest());

        verify(userService, never()).createUser(any(UserDTO.class));
    }

    @Test
    public void createUser_WithMalformedEmail_Returns400() throws Exception {
        UserDTO request = buildCreateRequest();
        request.setEmail("not-an-email");

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isBadRequest());
    }

    @Test
    public void createUser_WithTooShortPassword_Returns400() throws Exception {
        UserDTO request = buildCreateRequest();
        request.setPassword("Sh0rt");

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isBadRequest());
    }

    @Test
    public void createUser_WithMalformedJson_Returns400() throws Exception {
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":"))
               .andExpect(status().isBadRequest());
    }

    private UserDTO buildCreateRequest() {
        UserDTO request = new UserDTO();
        request.setEmail("new.agent@kemper.com");
        request.setPassword("Str0ngPass");
        request.setFirstName("New");
        request.setLastName("Agent");
        request.setRole(User.Role.AGENT);
        return request;
    }
}
