package com.na.project.domain.admin.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.na.project.domain.admin.entity.Admin;
import com.na.project.domain.admin.entity.AdminRole;
import com.na.project.domain.admin.entity.AdminStatus;

public interface AdminRepository extends JpaRepository<Admin, Long> {
	Optional<Admin> findByEmailAndDeletedAtIsNull(String email);

	boolean existsByIdAndStatusAndRoleAndDeletedAtIsNull(Long id, AdminStatus status, AdminRole role);

	boolean existsByEmail(String email);

	boolean existsByPhoneNumber(String phoneNumber);
}