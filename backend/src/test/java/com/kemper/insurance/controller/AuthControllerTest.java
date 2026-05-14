package com.kemper.insurance.controller;

import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.service.AuthService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    public void login_returnsSuccessResponse() {
        com.kemper.insurance.model.dto.LoginRequestDTO request =
                new com.kemper.insurance.model.dto.LoginRequestDTO("admin@kemper.com", "password");
        Map<String, Object> tokenData = Map.of(
                "token", "jwt-token",
                "tokenType", "Bearer",
                "expiresIn", 86400
        );
        when(authService.login(any())).thenReturn(tokenData);

        ResponseEntity<?> response = authController.login(request);

        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    public void logout_withUserDetails() {
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                "admin@kemper.com", "hash", java.util.Collections.emptyList());

        ResponseEntity<?> response = authController.logout(userDetails);

        assertEquals(200, response.getStatusCodeValue());
        verify(authService).logout("admin@kemper.com");
    }

    @Test
    public void logout_withNullUserDetails() {
        ResponseEntity<?> response = authController.logout(null);

        assertEquals(200, response.getStatusCodeValue());
        verify(authService, never()).logout(any());
    }

    @Test
    public void getCurrentUser_authenticated() {
        UserDTO dto = new UserDTO();
        dto.setEmail("admin@kemper.com");
        dto.setFirstName("Admin");
        dto.setLastName("User");
        when(authService.getCurrentUser()).thenReturn(dto);

        ResponseEntity<?> response = authController.getCurrentUser();

        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    public void getCurrentUser_notAuthenticated() {
        when(authService.getCurrentUser()).thenReturn(null);

        ResponseEntity<?> response = authController.getCurrentUser();

        assertEquals(200, response.getStatusCodeValue());
    }
}
