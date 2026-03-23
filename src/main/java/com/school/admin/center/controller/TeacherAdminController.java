package com.school.admin.center.controller;

import com.school.admin.center.model.TeacherAccount;
import com.school.admin.center.service.TeacherService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/teachers")
public class TeacherAdminController {

    private final TeacherService teacherService;

    public TeacherAdminController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping
    public String listTeachers(Model model, @AuthenticationPrincipal TeacherAccount account,
                               @RequestParam(value = "error", required = false) String error,
                               @RequestParam(value = "success", required = false) String success) {
        model.addAttribute("pageTitle", "Teacher Administration");
        model.addAttribute("account", account);
        model.addAttribute("teachers", teacherService.listTeachers());
        model.addAttribute("error", error);
        model.addAttribute("success", success);
        return "teachers/list";
    }

    @GetMapping("/new")
    public String newTeacherForm(Model model, @AuthenticationPrincipal TeacherAccount account,
                                 @RequestParam(value = "error", required = false) String error) {
        model.addAttribute("pageTitle", "Create Teacher Account");
        model.addAttribute("account", account);
        model.addAttribute("error", error);
        return "teachers/form";
    }

    @PostMapping
    public String createTeacher(@RequestParam String fullName,
                                @RequestParam String email,
                                @RequestParam String role,
                                @RequestParam String department,
                                @RequestParam String initialPassword,
                                @AuthenticationPrincipal TeacherAccount account) {
        try {
            teacherService.createTeacherAccount(fullName, email, role, department, initialPassword, account.getEmail());
            return "redirect:/admin/teachers?success=Teacher+account+created";
        } catch (Exception ex) {
            return "redirect:/admin/teachers/new?error=" + ex.getMessage().replace(" ", "+");
        }
    }

    @PostMapping("/{id}/reset")
    public String resetTeacherAccess(@PathVariable Long id,
                                     @RequestParam String updatedPassword,
                                     @RequestParam String resetToken,
                                     @AuthenticationPrincipal TeacherAccount account) {
        try {
            teacherService.resetTeacherAccess(id, updatedPassword, resetToken, account.getEmail());
            return "redirect:/admin/teachers?success=Teacher+access+updated";
        } catch (Exception ex) {
            return "redirect:/admin/teachers?error=" + ex.getMessage().replace(" ", "+");
        }
    }

    @PostMapping("/{id}/issue-reset-token")
    public String issueResetToken(@PathVariable Long id,
                                  @AuthenticationPrincipal TeacherAccount account) {
        try {
            teacherService.issueResetVerificationToken(id, account.getEmail());
            return "redirect:/admin/teachers?success=Reset+token+issued";
        } catch (Exception ex) {
            return "redirect:/admin/teachers?error=" + ex.getMessage().replace(" ", "+");
        }
    }
}
