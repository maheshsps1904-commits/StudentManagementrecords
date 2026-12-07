package com.campus.studentmanagement.repository;

import com.campus.studentmanagement.entity.AppUser;
import com.campus.studentmanagement.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    long countByApproved(boolean approved);

    long countByRole(Role role);

    List<AppUser> findAllByOrderByCreatedAtDesc();
}
