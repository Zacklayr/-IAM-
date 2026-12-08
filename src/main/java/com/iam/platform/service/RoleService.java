package com.iam.platform.service;

import com.iam.platform.Role;
import com.iam.platform.entity.RoleEntity;
import com.iam.platform.repository.RoleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service("roleManagementService")
@Transactional
public class RoleService {

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    // Получить все роли
    @Transactional(readOnly = true)
    public List<RoleEntity> getAllRoles() {
        return roleRepository.findAll();
    }

    // Найти роль по ID
    @Transactional(readOnly = true)
    public Optional<RoleEntity> getRoleById(Long id) {
        return roleRepository.findById(id);
    }

    // Найти роль по названию
    @Transactional(readOnly = true)
    public Optional<RoleEntity> getRoleByName(Role name) {
        return roleRepository.findByName(name);
    }

    // Создать роль
    public RoleEntity createRole(Role name, String description) {

        if (roleRepository.existsByName(name)) {
            throw new IllegalArgumentException(
                    "Такая роль уже существует: " + name
            );
        }

        RoleEntity role = new RoleEntity(name, description);

        return roleRepository.save(role);
    }

    // Удалить роль
    public void deleteRole(Long id) {

        if (!roleRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Роль не найдена: " + id
            );
        }

        roleRepository.deleteById(id);
    }
}
