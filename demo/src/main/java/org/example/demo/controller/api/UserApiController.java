package org.example.demo.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.demo.dto.UserSummaryDto;
import org.example.demo.model.User;
import org.example.demo.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users API", description = "REST API для управления пользователями и профилем")
public class UserApiController {

    private final UserService userService;

    public UserApiController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Получить список пользователей")
    public List<UserSummaryDto> getAllUsers() {
        return userService.findAll().stream()
                .map(UserSummaryDto::fromEntity)
                .collect(Collectors.toList());
    }

    private User resolveUser(org.springframework.security.core.Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        Object principal = auth.getPrincipal();
        if (principal instanceof User user) {
            return user;
        }
        return userService.findByEmail(auth.getName());
    }

    @GetMapping("/me")
    @Operation(summary = "Получить данные текущего пользователя")
    public ResponseEntity<UserSummaryDto> getCurrentUser(org.springframework.security.core.Authentication auth) {
        User currentUser = resolveUser(auth);
        if (currentUser == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(UserSummaryDto.fromEntity(currentUser));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить пользователя по ID")
    public ResponseEntity<UserSummaryDto> getUserById(@PathVariable Long id) {
        User user = userService.findById(id);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(UserSummaryDto.fromEntity(user));
    }
}
