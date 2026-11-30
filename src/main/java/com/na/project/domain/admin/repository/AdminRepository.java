package com.na.project.domain.admin.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.na.project.domain.admin.entity.Admin;

public interface AdminRepository extends JpaRepository<Admin, Long> {
	Optional<Admin> findByEmailAndDeletedAtIsNull(String email);

	boolean existsByEmail(String email);

	boolean existsByPhoneNumber(String phoneNumber);
}