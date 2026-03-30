package com.ecommerce.user.service;

import com.ecommerce.user.domain.User;
import com.ecommerce.user.domain.UserAddress;
import com.ecommerce.user.domain.UserRole;
import com.ecommerce.user.dto.*;
import com.ecommerce.user.event.UserEventPublisher;
import com.ecommerce.user.exception.UserAlreadyExistsException;
import com.ecommerce.user.exception.UserNotFoundException;
import com.ecommerce.user.mapper.UserMapper;
import com.ecommerce.user.repository.UserAddressRepository;
import com.ecommerce.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private UserAddressRepository userAddressRepository;
    @Mock private UserMapper userMapper;
    @Mock private UserEventPublisher userEventPublisher;

    @InjectMocks
    private UserService userService;

    private UUID userId;
    private User sampleUser;
    private UserResponse sampleResponse;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        sampleUser = createSampleUser();
        sampleResponse = new UserResponse(userId, "john@example.com", "John", "Doe", "555-1234", UserRole.CUSTOMER, true, Instant.now());
    }

    @Nested
    @DisplayName("createUser")
    class CreateUser {
        @Test
        @DisplayName("should create user successfully")
        void shouldCreateUser() {
            var request = new CreateUserRequest("john@example.com", "John", "Doe", "555-1234", "password");
            when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
            when(userMapper.toEntity(request)).thenReturn(sampleUser);
            when(userRepository.save(any(User.class))).thenReturn(sampleUser);
            when(userMapper.toResponse(sampleUser)).thenReturn(sampleResponse);

            UserResponse response = userService.createUser(request);

            assertThat(response.email()).isEqualTo("john@example.com");
            verify(userEventPublisher).publishUserRegistered(sampleUser);
        }

        @Test
        @DisplayName("should throw when email already exists")
        void shouldThrowWhenEmailExists() {
            var request = new CreateUserRequest("john@example.com", "John", "Doe", "555-1234", "password");
            when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

            assertThatThrownBy(() -> userService.createUser(request))
                    .isInstanceOf(UserAlreadyExistsException.class)
                    .hasMessageContaining("john@example.com");
        }
    }

    @Nested
    @DisplayName("getUserById")
    class GetUserById {
        @Test
        @DisplayName("should return user when found")
        void shouldReturnUser() {
            when(userRepository.findById(userId)).thenReturn(Optional.of(sampleUser));
            when(userMapper.toResponse(sampleUser)).thenReturn(sampleResponse);

            UserResponse response = userService.getUserById(userId);

            assertThat(response.id()).isEqualTo(userId);
        }

        @Test
        @DisplayName("should throw when not found")
        void shouldThrowWhenNotFound() {
            when(userRepository.findById(userId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.getUserById(userId))
                    .isInstanceOf(UserNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("updateUser")
    class UpdateUser {
        @Test
        @DisplayName("should update only non-null fields")
        void shouldUpdateNonNullFields() {
            when(userRepository.findById(userId)).thenReturn(Optional.of(sampleUser));
            when(userRepository.save(any(User.class))).thenReturn(sampleUser);
            when(userMapper.toResponse(any())).thenReturn(sampleResponse);
            var request = new UpdateUserRequest("Jane", null, null);

            userService.updateUser(userId, request);

            assertThat(sampleUser.getFirstName()).isEqualTo("Jane");
            assertThat(sampleUser.getLastName()).isEqualTo("Doe"); // unchanged
        }
    }

    @Nested
    @DisplayName("deleteUser")
    class DeleteUser {
        @Test
        @DisplayName("should soft-delete user")
        void shouldSoftDelete() {
            when(userRepository.findById(userId)).thenReturn(Optional.of(sampleUser));
            when(userRepository.save(any())).thenReturn(sampleUser);

            userService.deleteUser(userId);

            assertThat(sampleUser.isActive()).isFalse();
        }
    }

    private User createSampleUser() {
        User user = new User();
        user.setId(userId);
        user.setEmail("john@example.com");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPhone("555-1234");
        user.setActive(true);
        return user;
    }
}
