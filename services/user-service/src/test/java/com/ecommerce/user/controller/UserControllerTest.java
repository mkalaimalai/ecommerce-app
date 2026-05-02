package com.ecommerce.user.controller;

import com.ecommerce.user.dto.*;
import com.ecommerce.user.exception.GlobalExceptionHandler;
import com.ecommerce.user.exception.UserAlreadyExistsException;
import com.ecommerce.user.exception.UserNotFoundException;
import com.ecommerce.user.domain.UserRole;
import com.ecommerce.user.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private UserService userService;

    private final UUID userId = UUID.randomUUID();
    private final UserResponse sampleResponse = new UserResponse(
            userId, "john@example.com", "John", "Doe", "555-1234", UserRole.CUSTOMER, true, null);

    @Test
    @DisplayName("POST /api/users → 201")
    void createUser_returnsCreated() throws Exception {
        when(userService.createUser(any())).thenReturn(sampleResponse);

        var request = new CreateUserRequest("john@example.com", "John", "Doe", "555-1234", "password");

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    @DisplayName("POST /api/users → 409 on duplicate email")
    void createUser_returnsConflict() throws Exception {
        when(userService.createUser(any())).thenThrow(new UserAlreadyExistsException("Already exists"));

        var request = new CreateUserRequest("john@example.com", "John", "Doe", "555-1234", "password");

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("GET /api/users/{id} → 200")
    void getUser_returnsOk() throws Exception {
        when(userService.getUserById(userId)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    @DisplayName("GET /api/users/{id} → 404")
    void getUser_returnsNotFound() throws Exception {
        when(userService.getUserById(userId)).thenThrow(new UserNotFoundException(userId));

        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/users/{id} → 204")
    void deleteUser_returnsNoContent() throws Exception {
        doNothing().when(userService).deleteUser(userId);

        mockMvc.perform(delete("/api/users/{id}", userId))
                .andExpect(status().isNoContent());
    }
}
