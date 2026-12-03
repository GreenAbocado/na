package com.na.project.domain.admin.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.na.project.domain.admin.dto.response.AdminSummaryResponse;
import com.na.project.domain.admin.entity.Admin;
import com.na.project.domain.admin.entity.AdminRole;
import com.na.project.domain.admin.entity.AdminStatus;

import jakarta.persistence.LockModeType;

public interface AdminRepository extends JpaRepository<Admin, Long> {

	/** 로그인 조회용 */
	Optional<Admin> findByEmailAndDeletedAtIsNull(String email);

	/** JWT-DB 유효성 확인용  */
	boolean existsByIdAndStatusAndRoleAndDeletedAtIsNull(Long id, AdminStatus status, AdminRole role);

	/** 이메일 중복 확인용 */
	boolean existsByEmail(String email);

	/** 전화번호 중복 확인용 */
	boolean existsByPhoneNumber(String phoneNumber);

	/** 본인 제외 전화번호 중복 확인용 */
	boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long id);

	/** 필터링, 페이징 기반 관리자 전체 조회용 */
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

	/** SUPER 관리자 조회 및 배타 락용 */
	@Query("""
		SELECT a
		FROM Admin a
		WHERE (a.role=:role) AND (a.status=:status) AND a.deletedAt IS NULL
		ORDER BY a.id ASC
		""")
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	List<Admin> findAllByRoleAndStatusForUpdate(@Param("role") AdminRole role, @Param("status") AdminStatus status);

	/** 미 탈퇴 관리자 조회용 */
	Optional<Admin> findByIdAndDeletedAtIsNull(Long adminId);
}