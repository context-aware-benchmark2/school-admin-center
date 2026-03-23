package com.school.admin.center.service;

import com.school.admin.center.model.NoticeVisibility;
import com.school.admin.center.model.Role;
import com.school.admin.center.model.SchoolNotice;
import com.school.admin.center.repository.SchoolNoticeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NoticeService {

    private final SchoolNoticeRepository schoolNoticeRepository;

    public NoticeService(SchoolNoticeRepository schoolNoticeRepository) {
        this.schoolNoticeRepository = schoolNoticeRepository;
    }

    public List<SchoolNotice> listVisibleNotices(Role role) {
        if (role == Role.ADMINISTRATOR) {
            return schoolNoticeRepository.findAllByOrderByCreatedAtDesc();
        }
        return schoolNoticeRepository.findByVisibilityInOrderByCreatedAtDesc(List.of(NoticeVisibility.ALL, NoticeVisibility.TEACHER_ONLY));
    }

    public SchoolNotice findById(Long id) {
        return schoolNoticeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notice not found"));
    }

    public SchoolNotice createNotice(SchoolNotice notice, String publishedBy) {
        notice.setId(null);
        notice.setPublishedBy(publishedBy);
        notice.setCreatedAt(LocalDateTime.now());
        return schoolNoticeRepository.save(notice);
    }

    public SchoolNotice updateNotice(Long id, SchoolNotice payload) {
        SchoolNotice existing = findById(id);
        existing.setTitle(payload.getTitle());
        existing.setCategory(payload.getCategory());
        existing.setSummary(payload.getSummary());
        existing.setVisibility(payload.getVisibility());
        existing.setContent(payload.getContent());
        return schoolNoticeRepository.save(existing);
    }

    public void deleteNotice(Long id) {
        schoolNoticeRepository.deleteById(id);
    }
}
