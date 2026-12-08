
package com.iam.platform.controller;

import com.iam.platform.Role;
import com.iam.platform.service.UserRoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users/{userId}/roles")
public class UserRoleController {

    private final UserRoleService userRoleService;

    public UserRoleController(UserRoleService userRoleService) {
        this.userRoleService = userRoleService;
    }

    // Получить все роли пользователя
    @GetMapping
    public ResponseEntity<List<String>> getUserRoles(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                userRoleService.getUserRoles(userId)
        );
    }

    // Назначить роль пользователю
    @PostMapping
    public ResponseEntity<Map<String, String>> assignRole(
            @PathVariable Long userId,
            @RequestBody AssignRoleRequest request) {

        Role role = Role.valueOf(request.roleName());

        userRoleService.assignRole(userId, role);

        return ResponseEntity.ok(Map.of(
                "message", "Role assigned successfully",
                "role", role.name()
        ));
    }

    // Удалить роль пользователя
    @DeleteMapping("/{roleName}")
    public ResponseEntity<Map<String, String>> removeRole(
            @PathVariable Long userId,
            @PathVariable String roleName) {

        Role role = Role.valueOf(roleName);

        userRoleService.removeRole(userId, role);

        return ResponseEntity.ok(Map.of(
                "message", "Role removed successfully",
                "role", role.name()
        ));
    }

    public record AssignRoleRequest(String roleName) {
    }
}

