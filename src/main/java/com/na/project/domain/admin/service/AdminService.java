package com.na.project.domain.admin.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.na.project.domain.admin.dto.request.AdminPasswordUpdateRequest;
import com.na.project.domain.admin.dto.request.AdminProfileUpdateRequest;
import com.na.project.domain.admin.dto.request.AdminSearchRequest;
import com.na.project.domain.admin.dto.request.AdminSignupRequest;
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
		Admin admin = findById(adminId);
		return AdminMeResponse.from(admin);
	}

	@Transactional(readOnly = true)
	public PageResponse<AdminSummaryResponse> getAll(AdminSearchRequest request) {
		return PageResponse.from(
			adminRepository.findAllInPage(request.toPageable(), request.keyword(), request.role(), request.status()));
	}

	@Transactional(readOnly = true)
	public AdminDetailResponse getOne(Long adminId) {
		return AdminDetailResponse.from(findById(adminId));
	}

	@Transactional
	public AdminMeResponse updateProfile(Long adminId, AdminProfileUpdateRequest request) {
		Admin admin = findById(adminId);

		if (!admin.getPhoneNumber().equals(request.phoneNumber()) && adminRepository.existsByPhoneNumber(
			request.phoneNumber())) {
			throw new CustomException(ErrorCode.DUPLICATED_PHONE_NUMBER);
		}
		admin.updateProfile(request.name(), request.phoneNumber());
		return AdminMeResponse.from(admin);
	}

	@Transactional
	public void updatePassword(Long adminId, AdminPasswordUpdateRequest request) {
		Admin admin = findById(adminId);

		if (!passwordEncoder.matches(request.currentPassword(), admin.getPassword())) {
			throw new CustomException(ErrorCode.PASSWORD_MISMATCH);
		}
		admin.changePassword(passwordEncoder.encode(request.newPassword()));
	}

	// TODO: 동시성 락 (동시에 2명 이상의 슈퍼관리자가 탈퇴할 때 슈퍼관리자가 없어질 수 있음)
	@Transactional
	public void deleteMe(Long adminId) {
		Admin admin = findById(adminId);

		// 마지막 SUPER 관리자 탈퇴 불가
		if (admin.isSuper() && adminRepository.countByRoleAndStatusAndDeletedAtIsNull(AdminRole.SUPER,
			AdminStatus.ACTIVE) <= 1) {
			throw new CustomException(ErrorCode.LAST_SUPER_ADMIN);
		}
		admin.delete();
	}

	private Admin findById(Long adminId) {
		return adminRepository.findById(adminId)
			.orElseThrow(() -> new CustomException(ErrorCode.ADMIN_NOT_FOUND));
	}
}