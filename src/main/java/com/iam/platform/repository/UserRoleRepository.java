package com.iam.platform.repository;

import com.iam.platform.entity.UserRole;
import java.utiliListository.JpaRepository;


import java.util.List;
comiamplatform.entity.UserRole
public interface UserRoleRepository
        extends JpaRepository<UserRole, UserRole.UserRoleId> {

    List<UserRole> findByUserId(Long userId);

    boolean existsByUserIdAndRoleId(Long userId, Long roleId);

    void deleteByUserIdAndRoleId(Long userId, Long roleId);
}
