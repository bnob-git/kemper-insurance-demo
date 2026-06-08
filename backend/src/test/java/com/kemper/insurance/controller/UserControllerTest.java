package com.kemper.insurance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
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
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
        testUserDTO.setEmail("john.doe@kemper.com");
        testUserDTO.setFirstName("John");
        testUserDTO.setLastName("Doe");
        testUserDTO.setRole(User.Role.AGENT);
        testUserDTO.setActive(true);
    }

    // --------------------------------------------------------
    // GET /api/users
    // --------------------------------------------------------

    @Test
    public void getAllUsers_ReturnsList() throws Exception {
        when(userService.getAllUsers()).thenReturn(Arrays.asList(testUserDTO));

        mockMvc.perform(get("/api/users"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data", hasSize(1)))
               .andExpect(jsonPath("$.data[0].email", is("john.doe@kemper.com")));

        verify(userService).getAllUsers();
    }

    @Test
    public void getAllUsers_Empty_ReturnsEmptyList() throws Exception {
        when(userService.getAllUsers()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/users"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data", hasSize(0)));
    }

    // --------------------------------------------------------
    // GET /api/users/{id}
    // --------------------------------------------------------

    @Test
    public void getUserById_Exists_ReturnsUser() throws Exception {
        when(userService.getUserById(1L)).thenReturn(testUserDTO);

        mockMvc.perform(get("/api/users/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.email", is("john.doe@kemper.com")));
    }

    // --------------------------------------------------------
    // POST /api/users
    // --------------------------------------------------------

    @Test
    public void createUser_Valid_Returns201() throws Exception {
        UserDTO inputDTO = new UserDTO();
        inputDTO.setEmail("new@kemper.com");
        inputDTO.setPassword("StrongPass1");
        inputDTO.setFirstName("New");
        inputDTO.setLastName("User");
        inputDTO.setRole(User.Role.CUSTOMER);

        UserDTO createdDTO = new UserDTO();
        createdDTO.setId(2L);
        createdDTO.setEmail("new@kemper.com");
        createdDTO.setFirstName("New");
        createdDTO.setLastName("User");
        createdDTO.setRole(User.Role.CUSTOMER);

        when(userService.createUser(any(UserDTO.class))).thenReturn(createdDTO);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputDTO)))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.email", is("new@kemper.com")));

        verify(userService).createUser(any(UserDTO.class));
    }

    @Test
    public void createUser_MissingEmail_Returns400() throws Exception {
        UserDTO inputDTO = new UserDTO();
        inputDTO.setPassword("StrongPass1");
        inputDTO.setFirstName("New");
        inputDTO.setLastName("User");
        inputDTO.setRole(User.Role.CUSTOMER);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputDTO)))
               .andExpect(status().isBadRequest());
    }

    @Test
    public void createUser_MissingFirstName_Returns400() throws Exception {
        UserDTO inputDTO = new UserDTO();
        inputDTO.setEmail("new@kemper.com");
        inputDTO.setPassword("StrongPass1");
        inputDTO.setLastName("User");
        inputDTO.setRole(User.Role.CUSTOMER);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputDTO)))
               .andExpect(status().isBadRequest());
    }
}
