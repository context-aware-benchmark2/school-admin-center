package com.school.admin.center.controller;

import com.school.admin.center.model.Role;
import com.school.admin.center.model.TeacherAccount;
import com.school.admin.center.service.AuthService;
import com.school.admin.center.service.NoticeService;
import com.school.admin.center.service.TeacherService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DashboardController {

    private final AuthService authService;
    private final NoticeService noticeService;
    private final TeacherService teacherService;

    public DashboardController(AuthService authService, NoticeService noticeService, TeacherService teacherService) {
        this.authService = authService;
        this.noticeService = noticeService;
        this.teacherService = teacherService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model,
                            @AuthenticationPrincipal TeacherAccount account) {
        Role role = account.getRole();
        model.addAttribute("pageTitle", "Dashboard");
        model.addAttribute("account", account);
        model.addAttribute("isAdmin", role == Role.ADMINISTRATOR);
        model.addAttribute("noticeCount", noticeService.listVisibleNotices(role).size());
        model.addAttribute("teacherCount", teacherService.listTeachers().size());
        return "dashboard";
    }

    @PostMapping("/dashboard/verify-access-token")
    public String verifyAccessToken(@AuthenticationPrincipal TeacherAccount account,
                                    @RequestParam String accessToken) {
        authService.verifyAccessToken(account.getEmail(), accessToken);
        return "redirect:/dashboard";
    }
}
