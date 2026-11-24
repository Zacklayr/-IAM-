package com.iam.platform.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequestMapping
public class WebController {

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model, Principal principal) {
        model.addAttribute("title", "Дашборд — IAM Platform");
        model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        return "redirect:/student/dashboard";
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
    public String studentAssignmentDetail(Model model, Principal principal) {
        model.addAttribute("title", "Задание");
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

    @GetMapping("/profile")
    public String profile() {
        return "redirect:/student/profile";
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
}
