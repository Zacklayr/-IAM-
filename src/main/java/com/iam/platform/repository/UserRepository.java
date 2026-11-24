package com.iam.platform.repository;

import com.iam.platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Поиск пользователя по username
    Optional<User> findByUsername(String username);

    // Поиск пользователя по email
    Optional<User> findByEmail(String email);

    // Проверка существования username
    boolean existsByUsername(String username);

    // Проверка существования email
    boolean existsByEmail(String email);
}