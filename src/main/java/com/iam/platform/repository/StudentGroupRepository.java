package com.iam.platform.repository;

import com.iam.platform.entity.StudentGroup;
import com.iam.platform.entity.Faculty;
import com.iam.platform.entity.Department;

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