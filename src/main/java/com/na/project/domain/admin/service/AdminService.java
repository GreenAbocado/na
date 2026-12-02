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

	@Transactional(readOnly = true)
	public AdminMeResponse getMe(Long adminId) {
		Admin admin = findByIdAndDeletedAtIsNull(adminId);
		return AdminMeResponse.from(admin);
	}

	@Transactional(readOnly = true)
	public PageResponse<AdminSummaryResponse> getAll(AdminSearchRequest request) {
		return PageResponse.from(
			adminRepository.findAllInPage(request.toPageable(), request.keyword(), request.role(), request.status()));
	}

	// 탈퇴 회원까지 조회 가능
	@Transactional(readOnly = true)
	public AdminDetailResponse getOne(Long adminId) {
		Admin admin = adminRepository.findById(adminId)
			.orElseThrow(() -> new CustomException(ErrorCode.ADMIN_NOT_FOUND));
		return AdminDetailResponse.from(admin);
	}

	@Transactional
	public AdminMeResponse updateProfile(Long adminId, AdminProfileUpdateRequest request) {
		Admin admin = findByIdAndDeletedAtIsNull(adminId);

		if (!admin.getPhoneNumber().equals(request.phoneNumber()) && adminRepository.existsByPhoneNumber(
			request.phoneNumber())) {
			throw new CustomException(ErrorCode.DUPLICATED_PHONE_NUMBER);
		}
		admin.updateProfile(request.name(), request.phoneNumber());
		return AdminMeResponse.from(admin);
	}

	@Transactional
	public void updatePassword(Long adminId, AdminPasswordUpdateRequest request) {
		Admin admin = findByIdAndDeletedAtIsNull(adminId);

		if (!passwordEncoder.matches(request.currentPassword(), admin.getPassword())) {
			throw new CustomException(ErrorCode.PASSWORD_MISMATCH);
		}
		admin.changePassword(passwordEncoder.encode(request.newPassword()));
	}

	// TODO: 동시성 락 (동시에 2명 이상의 슈퍼관리자가 탈퇴할 때 슈퍼관리자가 없어질 수 있음)
	@Transactional
	public void deleteMe(Long adminId) {
		Admin admin = findByIdAndDeletedAtIsNull(adminId);

		// 마지막 SUPER 관리자 탈퇴 불가
		if (admin.isSuper() && adminRepository.countByRoleAndStatusAndDeletedAtIsNull(AdminRole.SUPER,
			AdminStatus.ACTIVE) <= 1) {
			throw new CustomException(ErrorCode.LAST_SUPER_ADMIN);
		}
		admin.delete();
	}

	@Transactional
	public AdminDetailResponse changeRole(Long adminId, AdminRoleChangeRequest request) {
		Admin admin = findByIdAndDeletedAtIsNull(adminId);
		admin.changeRole(request.newRole());
		return AdminDetailResponse.from(admin);
	}

	@Transactional
	public AdminDetailResponse changeStatus(Long adminId, AdminStatusChangeRequest request) {
		Admin admin = findByIdAndDeletedAtIsNull(adminId);
		admin.changeStatus(request.newStatus());
		return AdminDetailResponse.from(admin);
	}

	// TODO: 동시성 락 (거절했는데 동시에 승인해서 다시 승인되는 경우), reject()도
	@Transactional
	public AdminDetailResponse approve(Long adminId) {
		Admin admin = findByIdAndDeletedAtIsNull(adminId);
		admin.approve();
		return AdminDetailResponse.from(admin);
	}

	@Transactional
	public AdminDetailResponse reject(Long adminId) {
		Admin admin = findByIdAndDeletedAtIsNull(adminId);
		admin.reject();
		return AdminDetailResponse.from(admin);
	}

	/*
		탈퇴하지 않은 관리자 조회 (본인/타 관리자 공용)
		본인은 인터셉터에서 확인하지만, 통과 직후 탈퇴될 가능성을 고려해 함께 확인
		(성능 차이는 크지 않음. 단, 조회 이후의 탈퇴는 막지 못함)
	 */
	private Admin findByIdAndDeletedAtIsNull(Long adminId) {
		return adminRepository.findByIdAndDeletedAtIsNull(adminId)
			.orElseThrow(() -> new CustomException(ErrorCode.ADMIN_NOT_FOUND));
	}
}