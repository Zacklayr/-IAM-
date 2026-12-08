package com.iam.platform.controller;

import com.iam.platform.dto.UserResponse;
import com.iam.platform.entity.User;
import com.iam.platform.service.UserService;
import com.iam.platform.service.UserRoleService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final UserRoleService userRoleService;

    public UserController(
            UserService userService,
            UserRoleService userRoleService) {

        this.userService = userService;
        this.userRoleService = userRoleService;
    }

    // Получить список пользователей
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        List<UserResponse> users = userService.getAllUsers()
                .stream()
                .map(this::convertToResponse)
                .toList();

        return ResponseEntity.ok(users);
    }

    // Получить пользователя по ID
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id) {

        return userService.getUserById(id)
                .map(this::convertToResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.notFound().build();
        }

        String username = authentication.getName();
        return userService.getUserByUsername(username)
                .map(this::convertToResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Преобразовать User в безопасный DTO
    private UserResponse convertToResponse(User user) {

        List<String> roles =
                userRoleService.getUserRoles(user.getId());

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getStatus(),
                user.getMfaEnabled(),
                user.getCreatedAt(),
                roles
        );
    }
}
