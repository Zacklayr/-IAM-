package com.service;

import com.iam.platform.domain.entity.StudentGroup;
import com.iam.platform.domain.entity.Faculty;
import com.iam.platform.domain.entity.Department;

import com.iam.platform.repository.StudentGroupRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StudentGroupService {

    private final StudentGroupRepository groupRepository;

    public StudentGroupService(
            StudentGroupRepository groupRepository
    ) {
        this.groupRepository = groupRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentGroup> getAllGroups() {
        return groupRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<StudentGroup> getGroupById(Long id) {
        return groupRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<StudentGroup> getGroupByName(String name) {
        return groupRepository.findByName(name);
    }

    @Transactional(readOnly = true)
    public List<StudentGroup> getGroupsByFaculty(Faculty faculty) {
        return groupRepository.findByFaculty(faculty);
    }

    @Transactional(readOnly = true)
    public List<StudentGroup> getGroupsByDepartment(
            Department department
    ) {
        return groupRepository.findByDepartment(department);
    }

    public StudentGroup createGroup(StudentGroup group) {

        if (groupRepository.existsByName(group.getName())) {
            throw new IllegalArgumentException(
                    "Такая учебная группа уже существует"
            );
        }

        return groupRepository.save(group);
    }

    public void deleteGroup(Long id) {

        if (!groupRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Группа не найдена: " + id
            );
        }

        groupRepository.deleteById(id);
    }
}