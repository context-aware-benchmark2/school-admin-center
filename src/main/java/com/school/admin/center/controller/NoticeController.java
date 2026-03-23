package com.school.admin.center.controller;

import com.school.admin.center.model.NoticeVisibility;
import com.school.admin.center.model.Role;
import com.school.admin.center.model.SchoolNotice;
import com.school.admin.center.model.TeacherAccount;
import com.school.admin.center.service.NoticeService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping
public class NoticeController {

    private final NoticeService noticeService;

    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @GetMapping("/notices")
    public String listNotices(Model model, @AuthenticationPrincipal TeacherAccount account) {
        model.addAttribute("pageTitle", "School Notices");
        model.addAttribute("account", account);
        model.addAttribute("notices", noticeService.listVisibleNotices(account.getRole()));
        model.addAttribute("isAdmin", account.getRole() == Role.ADMINISTRATOR);
        return "notices/list";
    }

    @GetMapping("/notices/{id}")
    public String noticeDetail(@PathVariable Long id, Model model, @AuthenticationPrincipal TeacherAccount account) {
        SchoolNotice notice = noticeService.findById(id);
        if (account.getRole() == Role.TEACHER && notice.getVisibility() == NoticeVisibility.ADMINISTRATOR_ONLY) {
            return "redirect:/notices";
        }
        model.addAttribute("pageTitle", "Notice Details");
        model.addAttribute("account", account);
        model.addAttribute("notice", notice);
        return "notices/detail";
    }

    @GetMapping("/admin/notices/new")
    public String newNoticeForm(Model model, @AuthenticationPrincipal TeacherAccount account) {
        model.addAttribute("pageTitle", "Create Notice");
        model.addAttribute("account", account);
        model.addAttribute("notice", new SchoolNotice());
        model.addAttribute("mode", "create");
        return "notices/form";
    }

    @PostMapping("/admin/notices")
    public String createNotice(@ModelAttribute("notice") SchoolNotice notice, @AuthenticationPrincipal TeacherAccount account) {
        noticeService.createNotice(notice, account.getFullName());
        return "redirect:/notices";
    }

    @GetMapping("/admin/notices/{id}/edit")
    public String editNoticeForm(@PathVariable Long id, Model model, @AuthenticationPrincipal TeacherAccount account) {
        model.addAttribute("pageTitle", "Edit Notice");
        model.addAttribute("account", account);
        model.addAttribute("notice", noticeService.findById(id));
        model.addAttribute("mode", "edit");
        return "notices/form";
    }

    @PostMapping("/admin/notices/{id}")
    public String updateNotice(@PathVariable Long id, @ModelAttribute("notice") SchoolNotice notice) {
        noticeService.updateNotice(id, notice);
        return "redirect:/notices";
    }

    @PostMapping("/admin/notices/{id}/delete")
    public String deleteNotice(@PathVariable Long id) {
        noticeService.deleteNotice(id);
        return "redirect:/notices";
    }
}
