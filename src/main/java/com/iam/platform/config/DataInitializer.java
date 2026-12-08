package com.iam.platform.config;

import com.iam.platform.Role;
import com.iam.platform.entity.*;
import com.iam.platform.repository.*;
import com.iam.platform.security.PasswordService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Component
@Profile({"test", "local"})
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordService passwordService;
    private final FacultyRepository facultyRepository;
    private final DepartmentRepository departmentRepository;
    private final StudentGroupRepository studentGroupRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final AttendanceRepository attendanceRepository;
    private final SyllabusRepository syllabusRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final GradeRepository gradeRepository;
    private final GradeHistoryRepository gradeHistoryRepository;

    public DataInitializer(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            PasswordService passwordService,
            FacultyRepository facultyRepository,
            DepartmentRepository departmentRepository,
            StudentGroupRepository studentGroupRepository,
            CourseRepository courseRepository,
            LessonRepository lessonRepository,
            AttendanceRepository attendanceRepository,
            SyllabusRepository syllabusRepository,
            AssignmentRepository assignmentRepository,
            SubmissionRepository submissionRepository,
            GradeRepository gradeRepository,
            GradeHistoryRepository gradeHistoryRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordService = passwordService;
        this.facultyRepository = facultyRepository;
        this.departmentRepository = departmentRepository;
        this.studentGroupRepository = studentGroupRepository;
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
        this.attendanceRepository = attendanceRepository;
        this.syllabusRepository = syllabusRepository;
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.gradeRepository = gradeRepository;
        this.gradeHistoryRepository = gradeHistoryRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (Role role : Role.values()) {
            if (roleRepository.findByName(role).isEmpty()) {
                roleRepository.save(new RoleEntity(role, role.name()));
            }
        }

        User teacher = createUser("teacher", "teacher@example.com", "Алексей", "Иванов");
        User student1 = createUser("student", "student@example.com", "Айжан", "Нурланова");
        User student2 = createUser("student2", "student2@example.com", "Данияр", "Сариев");
        User admin = createUser("admin", "admin@example.com", "Султан", "Администратор");
        User auditor = createUser("auditor", "auditor@example.com", "Дархан", "Аудитор");

        assignRole(teacher, Role.ROLE_TEACHER);
        assignRole(student1, Role.ROLE_STUDENT);
        assignRole(student2, Role.ROLE_STUDENT);
        assignRole(admin, Role.ROLE_SYSTEM_ADMIN);
        assignRole(auditor, Role.ROLE_AUDITOR);

        Faculty faculty = getOrCreateFaculty();
        Department department = getOrCreateDepartment(faculty);
        StudentGroup group = getOrCreateGroup(faculty, department);
        Course course = getOrCreateCourse(department);

        Lesson lesson = getOrCreateLesson(course, group, teacher);
        createAttendance(lesson, student1);
        createAttendance(lesson, student2);
        createSyllabus(course, group, teacher);
        Assignment assignment = createAssignment(course, teacher);
        createSubmission(assignment, student1);
        createGrade(student1, course, teacher);
    }

    private User createUser(String username, String email, String firstName, String lastName) {
        return userRepository.findByUsername(username).orElseGet(() -> {
            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setPasswordHash(passwordService.hashPassword("Demo1234"));
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setStatus("ACTIVE");
            user.setMfaEnabled(false);
            return userRepository.save(user);
        });
    }

    private void assignRole(User user, Role role) {
        RoleEntity roleEntity = roleRepository.findByName(role).orElseThrow();
        if (!userRoleRepository.existsByUserIdAndRoleId(user.getId(), roleEntity.getId())) {
            userRoleRepository.save(new UserRole(user.getId(), roleEntity.getId()));
        }
    }

    private Faculty getOrCreateFaculty() {
        return facultyRepository.findByCode("FIT").orElseGet(() ->
                facultyRepository.save(new Faculty(
                        "Факультет информационных технологий",
                        "FIT",
                        "Демо-факультет для защиты проекта")));
    }

    private Department getOrCreateDepartment(Faculty faculty) {
        return departmentRepository.findByCode("SE").orElseGet(() ->
                departmentRepository.save(new Department(
                        "Кафедра программной инженерии",
                        "SE",
                        "Демо-кафедра",
                        faculty)));
    }

    private StudentGroup getOrCreateGroup(Faculty faculty, Department department) {
        return studentGroupRepository.findByName("SE-24-01").orElseGet(() ->
                studentGroupRepository.save(new StudentGroup("SE-24-01", faculty, department)));
    }

    private Course getOrCreateCourse(Department department) {
        return courseRepository.findByCode("IAM-101").orElseGet(() ->
                courseRepository.save(new Course(
                        "Identity and Access Management",
                        "IAM-101",
                        "Основы IAM, аутентификация и авторизация",
                        5,
                        department)));
    }

    private Lesson getOrCreateLesson(Course course, StudentGroup group, User teacher) {
        if (!lessonRepository.findAll().isEmpty()) {
            return lessonRepository.findAll().get(0);
        }
        Lesson lesson = new Lesson();
        lesson.setCourse(course);
        lesson.setGroup(group);
        lesson.setTeacher(teacher);
        lesson.setStartsAt(OffsetDateTime.now().plusDays(1).withMinute(0).withSecond(0).withNano(0));
        lesson.setEndsAt(lesson.getStartsAt().plusMinutes(90));
        lesson.setRoom("A-201");
        lesson.setStatus("PLANNED");
        return lessonRepository.save(lesson);
    }

    private void createAttendance(Lesson lesson, User student) {
        if (attendanceRepository.findByLessonAndStudent(lesson, student).isPresent()) {
            return;
        }
        Attendance attendance = new Attendance();
        attendance.setLesson(lesson);
        attendance.setStudent(student);
        attendance.setStatus("PRESENT");
        attendanceRepository.save(attendance);
    }

    private void createSyllabus(Course course, StudentGroup group, User teacher) {
        if (!syllabusRepository.findAll().isEmpty()) {
            return;
        }
        Syllabus syllabus = new Syllabus();
        syllabus.setCourse(course);
        syllabus.setGroup(group);
        syllabus.setTeacher(teacher);
        syllabus.setTitle("Силлабус IAM-101");
        syllabus.setContent("Темы: аутентификация, MFA, RBAC, ABAC, JWT, аудит и защита API.");
        syllabus.setStatus("PUBLISHED");
        syllabusRepository.save(syllabus);
    }

    private Assignment createAssignment(Course course, User teacher) {
        if (!assignmentRepository.findAllByOrderByCreatedAtDesc().isEmpty()) {
            return assignmentRepository.findAllByOrderByCreatedAtDesc().get(0);
        }
        Assignment assignment = new Assignment();
        assignment.setCourse(course);
        assignment.setTeacher(teacher);
        assignment.setTitle("Проектирование RBAC-политики");
        assignment.setDescription("Составьте матрицу ролей и разрешений для университетской IAM-платформы.");
        assignment.setDueAt(OffsetDateTime.now().plusDays(14));
        assignment.setMaxScore(100);
        assignment.setStatus("PUBLISHED");
        return assignmentRepository.save(assignment);
    }

    private void createSubmission(Assignment assignment, User student) {
        if (submissionRepository.findByAssignmentAndStudent(assignment, student).isPresent()) {
            return;
        }
        Submission submission = new Submission();
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setContent("Матрица ролей: студенты, преподаватели, администратор и аудитор.");
        submission.setStatus("SUBMITTED");
        submissionRepository.save(submission);
    }

    private void createGrade(User student, Course course, User teacher) {
        if (!gradeRepository.findByStudentOrderByCreatedAtDesc(student).isEmpty()) {
            return;
        }
        Grade grade = new Grade();
        grade.setStudent(student);
        grade.setCourse(course);
        grade.setTeacher(teacher);
        grade.setValue(new BigDecimal("92.50"));
        grade.setReason("Демо-оценка за проверенную работу");
        Grade saved = gradeRepository.save(grade);

        GradeHistory history = new GradeHistory();
        history.setGrade(saved);
        history.setOldValue(null);
        history.setNewValue(saved.getValue());
        history.setReason("Первичная выставление оценки");
        history.setChangedBy(teacher);
        gradeHistoryRepository.save(history);
    }
}
