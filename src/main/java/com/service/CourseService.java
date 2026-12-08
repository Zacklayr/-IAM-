package com.iam.platform.service;

import com.iam.platform.domain.entity.Course;
import com.iam.platform.domain.entity.Department;
import com.iam.platform.repository.CourseRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Transactional(readOnly = true)
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Course> getCourseByCode(String code) {
        return courseRepository.findByCode(code);
    }

    @Transactional(readOnly = true)
    public List<Course> searchCourses(String name) {
        return courseRepository.findByNameContainingIgnoreCase(name);
    }

    @Transactional(readOnly = true)
    public List<Course> getCoursesByDepartment(
            Department department
    ) {
        return courseRepository.findByDepartment(department);
    }

    public Course createCourse(Course course) {

        if (course.getName() == null
                || course.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Название дисциплины обязательно"
            );
        }

        if (course.getCode() == null
                || course.getCode().isBlank()) {
            throw new IllegalArgumentException(
                    "Код дисциплины обязателен"
            );
        }

        if (course.getCredits() == null
                || course.getCredits() <= 0) {
            throw new IllegalArgumentException(
                    "Количество кредитов должно быть больше 0"
            );
        }

        if (courseRepository.existsByCode(course.getCode())) {
            throw new IllegalArgumentException(
                    "Дисциплина с таким кодом уже существует"
            );
        }

        return courseRepository.save(course);
    }

    public void deleteCourse(Long id) {

        if (!courseRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Дисциплина не найдена: " + id
            );
        }

        courseRepository.deleteById(id);
    }
}