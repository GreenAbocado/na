package com.na.project.domain.auth.admin;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.na.project.domain.admin.entity.Admin;
import com.na.project.domain.admin.repository.AdminRepository;
import com.na.project.domain.auth.dto.AuthLoginRequest;
import com.na.project.domain.auth.dto.AuthLoginResponse;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;
import com.na.project.global.security.jwt.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthAdminService {

	private final AdminRepository adminRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;

	@Transactional(readOnly = true)
	public AuthLoginResponse login(AuthLoginRequest request) {
		Admin admin = adminRepository.findByEmailAndDeletedAtIsNull(request.email())
			.orElseThrow(() -> new CustomException(ErrorCode.LOGIN_FAILED));

		if (!passwordEncoder.matches(request.password(), admin.getPassword())) {
			throw new CustomException(ErrorCode.LOGIN_FAILED);
		}

		if (!admin.isActive()) {
			throw new CustomException(ErrorCode.ADMIN_NOT_ACTIVE);
		}

		return new AuthLoginResponse(
			jwtUtil.generateToken(admin.getId(), admin.getRole().name())
		);
	}
}