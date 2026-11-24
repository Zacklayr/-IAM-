package com.iam.platform.repository;

import com.iam.platform.entity.Faculty;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FacultyRepository
        extends JpaRepository<Faculty, Long> {

    Optional<Faculty> findByName(String name);

    Optional<Faculty> findByCode(String code);

    boolean existsByName(String name);

    boolean existsByCode(String code);
}