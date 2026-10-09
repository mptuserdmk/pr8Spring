package org.example.demo.service;

import org.example.demo.model.Role;
import org.example.demo.model.User;
import org.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User admin;
    private User regularUser;

    @BeforeEach
    void setUp() {
        admin = new User();
        admin.setId(1L);
        admin.setEmail("admin@barbershop.com");
        admin.setRole(Role.ROLE_ADMIN);

        regularUser = new User();
        regularUser.setId(2L);
        regularUser.setEmail("client@barbershop.com");
        regularUser.setRole(Role.ROLE_USER);
    }

    @Test
    @DisplayName("Успешная регистрация пользователя: пароль хэшируется, присваивается ROLE_USER")
    void registerUser_Success() {
        String email = "newuser@test.com";
        String rawPass = "Secret123";
        String encodedPass = "$2a$10$hashedPasswordMock";

        when(repository.existsByEmail(email)).thenReturn(false);
        when(passwordEncoder.encode(rawPass)).thenReturn(encodedPass);
        when(repository.save(any(User.class))).thenAnswer(i -> {
            User u = i.getArgument(0);
            u.setId(10L);
            return u;
        });

        User registered = userService.registerUser(email, rawPass);

        assertNotNull(registered);
        assertEquals(10L, registered.getId());
        assertEquals(email, registered.getEmail());
        assertEquals(encodedPass, registered.getPassword());
        assertEquals(Role.ROLE_USER, registered.getRole());
        verify(passwordEncoder, times(1)).encode(rawPass);
        verify(repository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Попытка регистрации с уже существующим email вызывает ошибку")
    void registerUser_DuplicateEmail_ThrowsException() {
        String email = "existing@test.com";
        when(repository.existsByEmail(email)).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                userService.registerUser(email, "password123")
        );

        assertTrue(ex.getMessage().contains("уже существует"));
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Успешная смена роли пользователя администратором")
    void changeRole_Success() {
        when(repository.findById(2L)).thenReturn(Optional.of(regularUser));
        when(repository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User updated = userService.changeRole(2L, Role.ROLE_MODERATOR, admin.getEmail());

        assertEquals(Role.ROLE_MODERATOR, updated.getRole());
        verify(repository, times(1)).save(regularUser);
    }

    @Test
    @DisplayName("Защита от самоблокировки: администратор не может лишить себя роли ADMIN")
    void changeRole_SelfDemotion_ThrowsException() {
        when(repository.findById(1L)).thenReturn(Optional.of(admin));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                userService.changeRole(1L, Role.ROLE_USER, admin.getEmail())
        );

        assertTrue(ex.getMessage().contains("не может лишить себя прав"));
        verify(repository, never()).save(admin);
    }
}
