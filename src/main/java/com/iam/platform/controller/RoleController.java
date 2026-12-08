package com.iam.platform.controller;

import com.iam.platform.Role;
import com.iam.platform.entity.RoleEntity;
import com.iam.platform.service.RoleService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping
    public ResponseEntity<List<RoleEntity>> getAllRoles() {
        return ResponseEntity.ok(roleService.getAllRoles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRoleById(@PathVariable Long id) {
        return roleService.getRoleById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<RoleEntity> createRole(
            @RequestBody CreateRoleRequest request
    ) {
        Role role = Role.valueOf(request.name());

        RoleEntity created = roleService.createRole(
                role,
                request.description()
        );

        return ResponseEntity.ok(created);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteRole(
            @PathVariable Long id
    ) {
        roleService.deleteRole(id);

        return ResponseEntity.ok(
                Map.of("message", "Role deleted successfully")
        );
    }

    public record CreateRoleRequest(
            String name,
            String description
    ) {
    }
}
