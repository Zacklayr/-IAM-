package com.iam.platform.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;
import java.util.Map;

@Controller
@RequestMapping
public class WebController {

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Authentication authentication) {
        if (!isAuthenticated(authentication)) {
            return "redirect:/auth/login";
        }
        if (hasRole(authentication, "STUDENT")) {
            return "redirect:/student/dashboard";
        }
        if (hasRole(authentication, "TEACHER")) {
            return "redirect:/teacher/dashboard";
        }
        if (hasRole(authentication, "SYSTEM_ADMIN")) {
            return "redirect:/admin/dashboard";
        }
        return "redirect:/dashboard/role";
    }

    @GetMapping("/dashboard/role")
    public String roleDashboard(Model model, Authentication authentication, Principal principal) {
        if (!isAuthenticated(authentication)) {
            return "redirect:/auth/login";
        }
        String role = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring("ROLE_".length()))
                .findFirst()
                .orElse(null);
        if (role == null) {
            return "redirect:/auth/access-denied";
        }

        model.addAttribute("title", roleTitle(role));
        model.addAttribute("roleTitle", roleTitle(role));
        model.addAttribute("roleDescription", roleDescription(role));
        model.addAttribute("roleName", role);
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        model.addAttribute("auditAccess", "AUDITOR".equals(role));
        return "common/role-dashboard";
    }

    /* ---------- Auth ---------- */
    @GetMapping("/auth/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/auth/register")
    public String register() {
        return "auth/register";
    }

    @GetMapping("/auth/mfa")
    public String mfa() {
        return "auth/mfa";
    }

    @GetMapping("/auth/access-denied")
    public String accessDenied() {
        return "auth/access-denied";
    }

    @GetMapping("/auth/logout")
    public String logout() {
        return "redirect:/auth/login";
    }

    /* ---------- Student ---------- */
    @GetMapping("/student/dashboard")
    public String studentDashboard(Model model, Principal principal) {
        model.addAttribute("title", "Дашборд студента");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "student/dashboard";
    }

    @GetMapping("/student/schedule")
    public String studentSchedule(Model model, Principal principal) {
        model.addAttribute("title", "Расписание");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "student/schedule";
    }

    @GetMapping("/student/attendance")
    public String studentAttendance(Model model, Principal principal) {
        model.addAttribute("title", "QR-посещаемость");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "student/attendance";
    }

    @GetMapping("/student/assignments")
    public String studentAssignments(Model model, Principal principal) {
        model.addAttribute("title", "Задания");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "student/assignments";
    }

    @GetMapping("/student/assignment/{id}")
    public String studentAssignmentDetail(@PathVariable Long id, Model model, Principal principal) {
        model.addAttribute("title", "Задание");
        model.addAttribute("assignmentId", id);
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "student/assignment-detail";
    }

    @GetMapping("/student/grades")
    public String studentGrades(Model model, Principal principal) {
        model.addAttribute("title", "Оценки");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "student/grades";
    }

    @GetMapping("/student/profile")
    public String studentProfile(Model model, Principal principal) {
        model.addAttribute("title", "Профиль");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "student/profile";
    }

    @GetMapping("/student/syllabi")
    public String studentSyllabi(Model model, Principal principal) {
        model.addAttribute("title", "Силлабусы");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "student/syllabi";
    }

    @GetMapping("/profile")
    public String profile(Model model, Principal principal) {
        model.addAttribute("title", "Профиль");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "student/profile";
    }

    /* ---------- Teacher ---------- */
    @GetMapping("/teacher/dashboard")
    public String teacherDashboard(Model model, Principal principal) {
        model.addAttribute("title", "Дашборд преподавателя");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "teacher/dashboard";
    }

    @GetMapping("/teacher/lessons")
    public String teacherLessons(Model model, Principal principal) {
        model.addAttribute("title", "Занятия");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "teacher/lessons";
    }

    @GetMapping("/teacher/lessons/create")
    public String teacherCreateLesson(Model model, Principal principal) {
        model.addAttribute("title", "Создать занятие");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "teacher/create-lesson";
    }

    @GetMapping("/teacher/qr")
    public String teacherQr(Model model, Principal principal) {
        model.addAttribute("title", "QR-код посещаемости");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "teacher/qr";
    }

    @GetMapping("/teacher/syllabi")
    public String teacherSyllabi(Model model, Principal principal) {
        model.addAttribute("title", "Силлабусы");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "teacher/syllabi";
    }

    @GetMapping("/teacher/assignments")
    public String teacherAssignments(Model model, Principal principal) {
        model.addAttribute("title", "Задания");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "teacher/assignments";
    }

    @GetMapping("/teacher/reviews")
    public String teacherReviews(Model model, Principal principal) {
        model.addAttribute("title", "Проверка работ");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "teacher/reviews";
    }

    @GetMapping("/teacher/grades")
    public String teacherGrades(Model model, Principal principal) {
        model.addAttribute("title", "Оценки");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "teacher/grades";
    }

    /* ---------- Admin ---------- */
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model, Principal principal) {
        model.addAttribute("title", "Админ-панель");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "admin/dashboard";
    }

    @GetMapping("/admin/users")
    public String adminUsers(Model model, Principal principal) {
        model.addAttribute("title", "Пользователи");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "admin/users";
    }

    @GetMapping("/admin/roles")
    public String adminRoles(Model model, Principal principal) {
        model.addAttribute("title", "Роли и права");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "admin/roles";
    }

    @GetMapping("/admin/audit")
    public String adminAudit(Model model, Principal principal) {
        model.addAttribute("title", "Аудит");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "admin/audit";
    }

    @GetMapping("/error")
    public String error() {
        return "auth/access-denied";
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> ("ROLE_" + role).equals(authority.getAuthority()));
    }

    private String roleTitle(String role) {
        return Map.ofEntries(
                Map.entry("RECTOR", "Панель ректора"),
                Map.entry("VICE_RECTOR", "Панель проректора"),
                Map.entry("DEAN", "Панель декана"),
                Map.entry("DEPUTY_DEAN", "Панель заместителя декана"),
                Map.entry("DEPARTMENT_HEAD", "Панель заведующего кафедрой"),
                Map.entry("ADVISOR", "Панель эдвайзера"),
                Map.entry("SCHEDULE_MANAGER", "Панель диспетчера расписания"),
                Map.entry("REGISTRAR", "Панель регистратора"),
                Map.entry("ACADEMIC_OFFICER", "Панель учебного отдела"),
                Map.entry("ACCOUNTANT", "Финансовая панель"),
                Map.entry("CHIEF_ACCOUNTANT", "Панель главного бухгалтера"),
                Map.entry("SECURITY_ADMIN", "Панель безопасности"),
                Map.entry("AUDITOR", "Панель аудитора"),
                Map.entry("STUDENT", "Панель студента"),
                Map.entry("TEACHER", "Панель преподавателя"),
                Map.entry("SYSTEM_ADMIN", "Панель системного администратора")
        ).getOrDefault(role, "Рабочая панель");
    }

    private String roleDescription(String role) {
        return Map.ofEntries(
                Map.entry("RECTOR", "Сводная информация университета и контроль подразделений."),
                Map.entry("VICE_RECTOR", "Отчеты и решения в пределах закрепленного направления."),
                Map.entry("DEAN", "Учебный процесс и показатели факультета."),
                Map.entry("DEPUTY_DEAN", "Группы, успеваемость и расписание факультета."),
                Map.entry("DEPARTMENT_HEAD", "Преподаватели, дисциплины и нагрузка кафедры."),
                Map.entry("ADVISOR", "Академическое сопровождение закрепленных студентов."),
                Map.entry("SCHEDULE_MANAGER", "Планирование расписания и управление аудиториями."),
                Map.entry("REGISTRAR", "Академический учет студентов и регистрация на дисциплины."),
                Map.entry("ACADEMIC_OFFICER", "Учебные планы, программы и учебная отчетность."),
                Map.entry("ACCOUNTANT", "Финансовые сведения в пределах предоставленных полномочий."),
                Map.entry("CHIEF_ACCOUNTANT", "Финансовый контроль и отчетность."),
                Map.entry("SECURITY_ADMIN", "Контроль политик безопасности и событий аудита."),
                Map.entry("AUDITOR", "Просмотр аудита и проверка соблюдения политик.")
        ).getOrDefault(role, "Рабочая панель IAM Platform.");
    }
}
