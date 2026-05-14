package com.kemper.insurance.controller;

import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.service.UserService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    public void getAllUsers_returnsUserList() {
        UserDTO dto = new UserDTO();
        dto.setEmail("agent@kemper.com");
        when(userService.getAllUsers()).thenReturn(List.of(dto));

        ResponseEntity<?> response = userController.getAllUsers();

        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    public void getUserById_returnsUser() {
        UserDTO dto = new UserDTO();
        dto.setEmail("agent@kemper.com");
        when(userService.getUserById(1L)).thenReturn(dto);

        ResponseEntity<?> response = userController.getUserById(1L);

        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    public void createUser_returnsCreatedUser() {
        UserDTO input = new UserDTO();
        input.setEmail("new@kemper.com");
        input.setPassword("ValidPass1");
        input.setFirstName("New");
        input.setLastName("User");
        input.setRole(User.Role.CUSTOMER);

        UserDTO created = new UserDTO();
        created.setEmail("new@kemper.com");
        when(userService.createUser(any())).thenReturn(created);

        ResponseEntity<?> response = userController.createUser(input);

        assertEquals(201, response.getStatusCodeValue());
    }
}
