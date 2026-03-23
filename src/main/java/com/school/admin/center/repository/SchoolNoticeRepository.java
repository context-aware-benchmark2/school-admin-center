package com.school.admin.center.repository;

import com.school.admin.center.model.NoticeVisibility;
import com.school.admin.center.model.SchoolNotice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SchoolNoticeRepository extends JpaRepository<SchoolNotice, Long> {
    List<SchoolNotice> findByVisibilityInOrderByCreatedAtDesc(List<NoticeVisibility> visibility);
    List<SchoolNotice> findAllByOrderByCreatedAtDesc();
}
