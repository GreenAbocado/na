package com.na.project.domain.admin.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.na.project.domain.admin.dto.response.AdminSummaryResponse;
import com.na.project.domain.admin.entity.Admin;
import com.na.project.domain.admin.entity.AdminRole;
import com.na.project.domain.admin.entity.AdminStatus;

public interface AdminRepository extends JpaRepository<Admin, Long> {
	Optional<Admin> findByEmailAndDeletedAtIsNull(String email);

	boolean existsByIdAndStatusAndRoleAndDeletedAtIsNull(Long id, AdminStatus status, AdminRole role);

	boolean existsByEmail(String email);

	boolean existsByPhoneNumber(String phoneNumber);

	// 전체 관리자 조회 (필터링 포함). 탈퇴 관리자도 모두 조회
	@Query("""
		SELECT new com.na.project.domain.admin.dto.response.AdminSummaryResponse(
			a.id, a.name, a.email, a.role, a.status
		)
		FROM Admin a
		WHERE (:role IS NULL OR a.role = :role) AND (:status IS NULL OR a.status = :status)
				AND (:keyword IS NULL OR a.name LIKE CONCAT('%', :keyword, '%'))
		""")
	Page<AdminSummaryResponse> findAllInPage(Pageable pageable, @Param("keyword") String keyword,
		@Param("role") AdminRole role, @Param("status") AdminStatus status);

	int countByRoleAndStatusAndDeletedAtIsNull(AdminRole role, AdminStatus status);

	Optional<Admin> findByIdAndDeletedAtIsNull(Long adminId);
}