package com.school.admin.center.repository;

import com.school.admin.center.model.Role;
import com.school.admin.center.model.TeacherAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherAccountRepository extends JpaRepository<TeacherAccount, Long> {
    Optional<TeacherAccount> findByEmail(String email);
    boolean existsByEmail(String email);
    List<TeacherAccount> findByRole(Role role);
}
