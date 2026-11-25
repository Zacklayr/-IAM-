package com.iam.platform.repository;

import com.iam.platform.domain.entity.StudentGroup;
import com.iam.platform.domain.entity.Faculty;
import com.iam.platform.domain.entity.Department;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentGroupRepository
        extends JpaRepository<StudentGroup, Long> {

    Optional<StudentGroup> findByName(String name);

    boolean existsByName(String name);

    List<StudentGroup> findByFaculty(Faculty faculty);

    List<StudentGroup> findByDepartment(Department department);
}