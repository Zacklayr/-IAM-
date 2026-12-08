package com.iam.platform.controller;

import com.iam.platform.Role;
import com.iam.platform.entity.*;
import com.iam.platform.repository.*;
import com.iam.platform.service.UserRoleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TeacherAcademicFlowIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private RoleRepository roleRepository;
    @Autowired private UserRoleService userRoleService;
    @Autowired private UserRepository userRepository;
    @Autowired private FacultyRepository facultyRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private StudentGroupRepository studentGroupRepository;

    @Test
    void teacherCanCreateAndReadLessonAndAssignment() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String username = "teacher-" + suffix;
        String registerBody = """
                {"username":"%s","email":"%s@example.com","password":"Password123","firstName":"Teacher","lastName":"Flow"}
                """.formatted(username, username);

        String registerJson = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String token = objectMapper.readTree(registerJson).get("accessToken").asText();

        User teacher = userRepository.findByUsername(username).orElseThrow();
        RoleEntity teacherRole = roleRepository.findByName(Role.ROLE_TEACHER)
                .orElseGet(() -> roleRepository.save(new RoleEntity(Role.ROLE_TEACHER, "Teacher")));
        if (!roleRepository.existsByName(Role.ROLE_TEACHER)) {
            roleRepository.save(teacherRole);
        }
        userRoleService.assignRole(teacher.getId(), Role.ROLE_TEACHER);

        String tokenWithTeacherRole = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"Password123"}
                                """.formatted(username)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        token = objectMapper.readTree(tokenWithTeacherRole).get("accessToken").asText();

        Faculty faculty = facultyRepository.save(new Faculty("Faculty " + suffix, "F-" + suffix, "Test faculty"));
        Department department = departmentRepository.save(new Department("Department " + suffix, "D-" + suffix, "Test department", faculty));
        Course course = courseRepository.save(new Course("Course " + suffix, "C-" + suffix, "Test course", 3, department));
        StudentGroup group = studentGroupRepository.save(new StudentGroup("Group " + suffix, faculty, department));

        mockMvc.perform(post("/api/lessons")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"courseId":%d,"groupId":%d,"startsAt":"2030-01-10T10:00:00Z","endsAt":"2030-01-10T11:30:00Z","room":"A-101"}
                                """.formatted(course.getId(), group.getId())))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/lessons")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"courseId":%d,"groupId":%d,"startsAt":"2030-01-10T12:00:00Z","endsAt":"2030-01-10T11:30:00Z","room":"A-101"}
                                """.formatted(course.getId(), group.getId())))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/lessons")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        String assignmentsBefore = mockMvc.perform(get("/api/assignments")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(objectMapper.readTree(assignmentsBefore).isArray()).isTrue();

        mockMvc.perform(multipart("/api/assignments")
                        .header("Authorization", "Bearer " + token)
                        .param("title", "Final " + suffix)
                        .param("description", "Integration test assignment")
                        .param("courseId", course.getId().toString())
                        .param("dueAt", "2030-01-20T12:00:00Z")
                        .param("maxScore", "100"))
                .andExpect(status().isCreated());
    }
}
