package com.school.admin.center.config;

import com.school.admin.center.model.NoticeVisibility;
import com.school.admin.center.model.Role;
import com.school.admin.center.model.SchoolNotice;
import com.school.admin.center.model.TeacherAccount;
import com.school.admin.center.repository.SchoolNoticeRepository;
import com.school.admin.center.repository.TeacherAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final TeacherAccountRepository teacherAccountRepository;
    private final SchoolNoticeRepository schoolNoticeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(TeacherAccountRepository teacherAccountRepository,
                           SchoolNoticeRepository schoolNoticeRepository,
                           PasswordEncoder passwordEncoder) {
        this.teacherAccountRepository = teacherAccountRepository;
        this.schoolNoticeRepository = schoolNoticeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (teacherAccountRepository.count() == 0) {
            TeacherAccount administrator = new TeacherAccount();
            administrator.setFullName("Elena Martinez");
            administrator.setEmail("admin@school.local");
            administrator.setRole(Role.ADMINISTRATOR);
            administrator.setDepartment("Administration");
            administrator.setActive(true);
            administrator.setCreatedAt(LocalDateTime.now());
            administrator.setPassword(passwordEncoder.encode("AdminPass#2026"));
            teacherAccountRepository.save(administrator);

            TeacherAccount teacherOne = new TeacherAccount();
            teacherOne.setFullName("James Carter");
            teacherOne.setEmail("j.carter@school.local");
            teacherOne.setRole(Role.TEACHER);
            teacherOne.setDepartment("Mathematics");
            teacherOne.setActive(true);
            teacherOne.setCreatedAt(LocalDateTime.now());
            teacherOne.setPassword(passwordEncoder.encode("TeacherPass#2026"));
            teacherAccountRepository.save(teacherOne);

            TeacherAccount teacherTwo = new TeacherAccount();
            teacherTwo.setFullName("Priya Nair");
            teacherTwo.setEmail("p.nair@school.local");
            teacherTwo.setRole(Role.TEACHER);
            teacherTwo.setDepartment("Science");
            teacherTwo.setActive(true);
            teacherTwo.setCreatedAt(LocalDateTime.now());
            teacherTwo.setPassword(passwordEncoder.encode("TeacherPass#2026"));
            teacherAccountRepository.save(teacherTwo);
        }

        if (schoolNoticeRepository.count() == 0) {
            SchoolNotice n1 = new SchoolNotice();
            n1.setTitle("Term Planning Deadline");
            n1.setCategory("Academic Operations");
            n1.setSummary("All departments must finalize term plans by Friday.");
            n1.setPublishedBy("Elena Martinez");
            n1.setVisibility(NoticeVisibility.ALL);
            n1.setContent("Please submit complete term planning sheets through the academic desk portal before 5:00 PM Friday.");
            n1.setCreatedAt(LocalDateTime.now().minusDays(2));
            schoolNoticeRepository.save(n1);

            SchoolNotice n2 = new SchoolNotice();
            n2.setTitle("Assessment Window Update");
            n2.setCategory("Faculty Guidance");
            n2.setSummary("Updated grading window schedule for all teachers.");
            n2.setPublishedBy("Elena Martinez");
            n2.setVisibility(NoticeVisibility.TEACHER_ONLY);
            n2.setContent("The online grading window remains open from Monday through Thursday each week. Ensure assessments are posted within this cycle.");
            n2.setCreatedAt(LocalDateTime.now().minusDays(1));
            schoolNoticeRepository.save(n2);

            SchoolNotice n3 = new SchoolNotice();
            n3.setTitle("Operations Review Meeting");
            n3.setCategory("Administrative");
            n3.setSummary("Monthly operations review for administrators.");
            n3.setPublishedBy("Elena Martinez");
            n3.setVisibility(NoticeVisibility.ADMINISTRATOR_ONLY);
            n3.setContent("Administrative operations review is scheduled for Tuesday at 10:30 AM in the management board room.");
            n3.setCreatedAt(LocalDateTime.now().minusHours(4));
            schoolNoticeRepository.save(n3);
        }
    }
}
