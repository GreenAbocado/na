package com.na.project.domain.admin.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.na.project.domain.admin.dto.request.AdminPasswordUpdateRequest;
import com.na.project.domain.admin.dto.request.AdminProfileUpdateRequest;
import com.na.project.domain.admin.dto.request.AdminRoleChangeRequest;
import com.na.project.domain.admin.dto.request.AdminSearchRequest;
import com.na.project.domain.admin.dto.request.AdminSignupRequest;
import com.na.project.domain.admin.dto.request.AdminStatusChangeRequest;
import com.na.project.domain.admin.dto.response.AdminDetailResponse;
import com.na.project.domain.admin.dto.response.AdminMeResponse;
import com.na.project.domain.admin.dto.response.AdminSummaryResponse;
import com.na.project.domain.admin.entity.Admin;
import com.na.project.domain.admin.entity.AdminRole;
import com.na.project.domain.admin.entity.AdminStatus;
import com.na.project.domain.admin.repository.AdminRepository;
import com.na.project.global.dto.PageResponse;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminService {
	private final AdminRepository adminRepository;
	private final PasswordEncoder passwordEncoder;

	/**
	 * 회원가입
	 *
	 * <p> SUPER 관리자로는 가입이 불가하며 {@link Admin#builder()},
	 * 이메일 또는 전화번호가 중복일 경우 예외를 던진다.
	 *
	 * <p> 같은 이메일 또는 전화번호를 동시 요청으로 중복 검사 통과 시 DB에서 UK 위반 예외 발생 가능 (낮은 확률)
	 * <br> 전역 예외 처리에서 409로 포괄적 처리
	 *
	 * @throws CustomException 이메일, 전화번호 중복
	 */
	@Transactional
	public void register(AdminSignupRequest request) {

		if (adminRepository.existsByEmail(request.email())) {
			throw new CustomException(ErrorCode.DUPLICATED_EMAIL);
		}

		if (adminRepository.existsByPhoneNumber(request.phoneNumber())) {
			throw new CustomException(ErrorCode.DUPLICATED_PHONE_NUMBER);
		}

		adminRepository.save(
			Admin.builder()
				.name(request.name())
				.email(request.email())
				.password(passwordEncoder.encode(request.password()))
				.phoneNumber(request.phoneNumber())
				.role(request.role())
				.build()
		);
	}

	/** 본인 프로필 조회 */
	@Transactional(readOnly = true)
	public AdminMeResponse getMe(Long adminId) {
		Admin admin = findByIdAndDeletedAtIsNull(adminId);
		return AdminMeResponse.from(admin);
	}

	/**
	 * 필터링 기반 전체 관리자 조회 (Super 전용)
	 *
	 * <p> 탈퇴된 회원들도 조회 가능
	 *
	 * @param request {@link AdminSearchRequest}
	 * @return {@link PageResponse}
	 */
	@Transactional(readOnly = true)
	public PageResponse<AdminSummaryResponse> getAll(AdminSearchRequest request) {
		return PageResponse.from(
			adminRepository.findAllInPage(request.toPageable(), request.keyword(), request.role(), request.status()));
	}

	/**
	 * 관리자 단건 조회 (Super 전용)
	 *
	 * <p> 탈퇴한 회원도 조회 가능
	 *
	 * @throws CustomException 관리자가 존재하지 않는 경우
	 * */
	@Transactional(readOnly = true)
	public AdminDetailResponse getOne(Long adminId) {
		Admin admin = adminRepository.findById(adminId)
			.orElseThrow(() -> new CustomException(ErrorCode.ADMIN_NOT_FOUND));
		return AdminDetailResponse.from(admin);
	}

	/**
	 * 본인 프로필 변경
	 *
	 * <p> 현재는 전화번호, 이름만 변경 가능
	 *
	 * <p> 동시성 문제: 본인 정보 변경 시 DB 삭제가 먼저 될 경우
	 * <br> 삭제에 따른 익명화 처리가 수정으로 덮어씌워지는 것을 낙관적 락을 통해 방지
	 * <br> (희박한 확률이지만 비즈니스 규칙 위반 대비)
	 *
	 * <p> 전화번호 중복 검증 ~ 커밋 사이에 동일한 전화번호가 먼저 저장될 경우,
	 * <br> DB UK 위반으로 DataIntegrityViolationException 발생 가능 (희박)
	 *
	 * @throws CustomException 전화번호 중복
	 */
	@Transactional
	public AdminMeResponse updateProfile(Long adminId, AdminProfileUpdateRequest request) {
		Admin admin = findByIdAndDeletedAtIsNull(adminId);

		if (adminRepository.existsByPhoneNumberAndIdNot(request.phoneNumber(), adminId)) {
			throw new CustomException(ErrorCode.DUPLICATED_PHONE_NUMBER);
		}
		admin.updateProfile(request.name(), request.phoneNumber());
		return AdminMeResponse.from(admin);
	}

	/**
	 * 본인 비밀번호 변경
	 *
	 * <p> 현재 비밀번호 일치 여부 확인 후 해시화 후 변경
	 *
	 * @throws CustomException 비밀번호 불일치
	 * */
	@Transactional
	public void updatePassword(Long adminId, AdminPasswordUpdateRequest request) {
		Admin admin = findByIdAndDeletedAtIsNull(adminId);

		if (!passwordEncoder.matches(request.currentPassword(), admin.getPassword())) {
			throw new CustomException(ErrorCode.PASSWORD_MISMATCH);
		}
		admin.changePassword(passwordEncoder.encode(request.newPassword()));
	}

	/**
	 * 본인 탈퇴
	 *
	 * <p> 마지막 남은 SUPER 관리자가 아닐 경우 탈퇴
	 *
	 * <p> 동시성 문제: SUPER 관리자가 모두 동시에 탈퇴할 경우, SUPER 관리자가 없어지는 문제를 비관적 락(배타)으로 방지
	 * <br> (희박한 확률이지만 비즈니스 규칙 위반 대비)
	 *
	 * @throws CustomException 마지막 SUPER 관리자의 탈퇴
	 * */
	@Transactional
	public void deleteMe(Long adminId) {
		Admin admin = findByIdAndDeletedAtIsNull(adminId);

		if (admin.isSuper() && adminRepository.findAllByRoleAndStatusForUpdate(AdminRole.SUPER,
			AdminStatus.ACTIVE).size() <= 1) {
			throw new CustomException(ErrorCode.LAST_SUPER_ADMIN);
		}
		admin.delete();
	}

	/**
	 * 관리자 역할 변경 (SUPER 전용)
	 *
	 * <p> SUPER 관리자를 제외한 관리자의 역할 변경
	 *
	 * <p> 동시성 문제: 관리자의 상태와 역할이 동시에 변경될 경우, 활성 상태가 아닌 SUPER 관리자가 존재하는 문제를 낙관적 락으로 방지
	 * <br> (희박한 확률이지만 비즈니스 규칙 위반 대비)
	 */
	@Transactional
	public AdminDetailResponse changeRole(Long adminId, AdminRoleChangeRequest request) {
		Admin admin = findByIdAndDeletedAtIsNull(adminId);
		admin.changeRole(request.newRole());
		return AdminDetailResponse.from(admin);
	}

	/**
	 * 관리자 상태 변경 (SUPER 전용)
	 *
	 * <p> SUPER 관리자를 제외한 관리자의 상태 변경
	 *
	 * <p> 동시성 문제: 관리자의 상태와 역할이 동시에 변경될 경우, 활성 상태가 아닌 SUPER 관리자가 존재하는 문제를 낙관적 락으로 방지
	 * <br> (희박한 확률이지만 비즈니스 규칙 위반 대비)
	 */
	@Transactional
	public AdminDetailResponse changeStatus(Long adminId, AdminStatusChangeRequest request) {
		Admin admin = findByIdAndDeletedAtIsNull(adminId);
		admin.changeStatus(request.newStatus());
		return AdminDetailResponse.from(admin);
	}

	/**
	 * 관리자 가입 승인 (SUPER 전용)
	 *
	 * <p> 관리자의 status를 PENDING -> ACTIVE 처리
	 *
	 * <p> 동시성 문제: 가입 승인과 거부/상태변경이 동시에 일어나는 경우, 상태 전이 규칙을 위반하는 문제를 낙관적 락으로 방지
	 * 승인이 먼저 처리되는 경우, ACTIVE->REJECTED / 거부가 먼저 처리되는 경우, REJECTED->ACTIVE
	 * <br> (희박한 확률이지만 비즈니스 규칙 위반 대비)
	 * */
	@Transactional
	public AdminDetailResponse approve(Long adminId) {
		Admin admin = findByIdAndDeletedAtIsNull(adminId);
		admin.approve();
		return AdminDetailResponse.from(admin);
	}

	/**
	 * 관리자 가입 거부 (SUPER 전용)
	 *
	 * <p> 관리자의 status를 PENDING -> REJECTED 처리
	 *
	 * <p> 동시성 문제: 가입 승인과 거부/상태변경이 동시에 일어나는 경우, 상태 전이 규칙을 위반하는 문제를 낙관적 락으로 방지
	 * 승인이 먼저 처리되는 경우, ACTIVE->REJECTED / 거부가 먼저 처리되는 경우, REJECTED->ACTIVE
	 * <br> (희박한 확률이지만 비즈니스 규칙 위반 대비)
	 * */
	@Transactional
	public AdminDetailResponse reject(Long adminId) {
		Admin admin = findByIdAndDeletedAtIsNull(adminId);
		admin.reject();
		return AdminDetailResponse.from(admin);
	}

	/**
	 * 탈퇴하지 않은 관리자 조회
	 *
	 * <p> 본인 수정/조회/삭제, 타관리자 가입/상태/역할 변경에 공통으로 사용
	 *
	 * @throws CustomException 관리자가 존재하지 않거나 삭제된 상태
	 * */
	private Admin findByIdAndDeletedAtIsNull(Long adminId) {
		return adminRepository.findByIdAndDeletedAtIsNull(adminId)
			.orElseThrow(() -> new CustomException(ErrorCode.ADMIN_NOT_FOUND));
	}
}