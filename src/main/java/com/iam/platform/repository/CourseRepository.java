package com.iam.platform.repository;

import com.iam.platform.domain.entity.Course;
import com.iam.platform.domain.entity.Department;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRepository
        extends JpaRepository<Course, Long> {

    Optional<Course> findByCode(String code);

    boolean existsByCode(String code);

    List<Course> findByNameContainingIgnoreCase(String name);

    List<Course> findByDepartment(Department department);
}