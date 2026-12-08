package com.iam.platform.service;

import com.iam.platform.entity.Department;
import com.iam.platform.entity.Faculty;
import com.iam.platform.repository.DepartmentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(
            DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Transactional(readOnly = true)
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Department> getDepartmentById(Long id) {
        return departmentRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Department> getDepartmentByCode(String code) {
        return departmentRepository.findByCode(code);
    }

    @Transactional(readOnly = true)
    public List<Department> getDepartmentsByFaculty(Faculty faculty) {
        return departmentRepository.findByFacultyId(faculty.getId());
    }

    public Department createDepartment(Department department) {

        if (departmentRepository.existsByName(department.getName())) {
            throw new IllegalArgumentException(
                    "Кафедра с таким названием уже существует"
            );
        }

        if (department.getCode() != null
                && departmentRepository.existsByCode(department.getCode())) {
            throw new IllegalArgumentException(
                    "Код кафедры уже используется"
            );
        }

        return departmentRepository.save(department);
    }

    public void deleteDepartment(Long id) {

        if (!departmentRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Кафедра не найдена: " + id
            );
        }

        departmentRepository.deleteById(id);
    }
}
