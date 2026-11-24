package com.iam.platform.repository;

import com.iam.platform.Role;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import com.iam.platform.entity.RoleEntity;

public interface RoleRepository extends JpaRepository<RoleEntity, Long> {

    Optional<RoleEntity> findByName(Role name);

    boolean existsByName(Role name);
}