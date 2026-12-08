package com.iam.platform.service;

import com.iam.platform.Role;
import com.iam.platform.entity.RoleEntity;
import com.iam.platform.entity.User;
import com.iam.platform.entity.UserRole;
import com.iam.platform.repository.RoleRepository;
import com.iam.platform.repository.UserRepository;
import com.iam.platform.repository.UserRoleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserRoleService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    public UserRoleService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
    }

    // Назначить роль пользователю
    public UserRole assignRole(Long userId, Role roleName) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found: " + userId));

        RoleEntity role = roleRepository.findByName(roleName)
                .orElseThrow(() ->
                        new IllegalArgumentException("Role not found: " + roleName));

        if (userRoleRepository.existsByUserIdAndRoleId(
                user.getId(), role.getId())) {
            throw new IllegalArgumentException(
                    "User already has this role"
            );
        }

        return userRoleRepository.save(
                new UserRole(user.getId(), role.getId())
        );
    }

    // Получить роли пользователя
    @Transactional(readOnly = true)
    public List<String> getUserRoles(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found: " + userId);
        }

        return userRoleRepository.findByUserId(userId)
                .stream()
                .map(UserRole::getRoleId)
                .map(roleId -> roleRepository.findById(roleId)
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Role not found: " + roleId
                                )))
                .map(role -> role.getName().name())
                .toList();
    }

    // Удалить роль пользователя
    public void removeRole(Long userId, Role roleName) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found: " + userId));

        RoleEntity role = roleRepository.findByName(roleName)
                .orElseThrow(() ->
                        new IllegalArgumentException("Role not found: " + roleName));

        if (!userRoleRepository.existsByUserIdAndRoleId(
                user.getId(), role.getId())) {
            throw new IllegalArgumentException(
                    "User does not have this role"
            );
        }

        userRoleRepository.deleteByUserIdAndRoleId(
                user.getId(), role.getId()
        );
    }
}
