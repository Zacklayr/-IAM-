package com.iam.platform.service;

import com.iam.platform.domain.entity.Faculty;
import com.iam.platform.repository.FacultyRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FacultyService {

    private final FacultyRepository facultyRepository;

    public FacultyService(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
    }

    @Transactional(readOnly = true)
    public List<Faculty> getAllFaculties() {
        return facultyRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Faculty> getFacultyById(Long id) {
        return facultyRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Faculty> getFacultyByCode(String code) {
        return facultyRepository.findByCode(code);
    }

    public Faculty createFaculty(Faculty faculty) {

        if (facultyRepository.existsByName(faculty.getName())) {
            throw new IllegalArgumentException(
                    "Факультет с таким названием уже существует"
            );
        }

        if (faculty.getCode() != null &&
                facultyRepository.existsByCode(faculty.getCode())) {
            throw new IllegalArgumentException(
                    "Такой код факультета уже существует"
            );
        }

        return facultyRepository.save(faculty);
    }

    public void deleteFaculty(Long id) {

        if (!facultyRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Факультет не найден: " + id
            );
        }

        facultyRepository.deleteById(id);
    }
}