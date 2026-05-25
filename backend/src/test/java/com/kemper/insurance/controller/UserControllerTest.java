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

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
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
        testUserDTO.setEmail("agent@kemper.com");
        testUserDTO.setFirstName("Jane");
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
               .andExpect(jsonPath("$.data[0].email", is("agent@kemper.com")));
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
    public void getUserById_ReturnsUser() throws Exception {
        when(userService.getUserById(1L)).thenReturn(testUserDTO);

        mockMvc.perform(get("/api/users/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.email", is("agent@kemper.com")));
    }

    // --------------------------------------------------------
    // POST /api/users
    // --------------------------------------------------------

    @Test
    public void createUser_ValidInput_ReturnsCreated() throws Exception {
        UserDTO newUser = new UserDTO();
        newUser.setEmail("new@kemper.com");
        newUser.setPassword("StrongPass1");
        newUser.setFirstName("New");
        newUser.setLastName("Agent");
        newUser.setRole(User.Role.AGENT);

        UserDTO createdUser = new UserDTO();
        createdUser.setId(10L);
        createdUser.setEmail("new@kemper.com");
        createdUser.setFirstName("New");
        createdUser.setLastName("Agent");
        createdUser.setRole(User.Role.AGENT);

        when(userService.createUser(any(UserDTO.class))).thenReturn(createdUser);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newUser)))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.email", is("new@kemper.com")));

        verify(userService).createUser(any(UserDTO.class));
    }
}
