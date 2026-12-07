package com.na.project.domain.admin.dto.response;

import java.time.LocalDateTime;

import com.na.project.domain.admin.entity.Admin;
import com.na.project.domain.admin.entity.AdminRole;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

// 본인의 프로필 조회 응답
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class AdminMeResponse {
	private final String name;
	private final String email;
	private final String phoneNumber;
	private final AdminRole role;
	private final LocalDateTime createdAt;

	public static AdminMeResponse from(Admin admin) {
		return new AdminMeResponse(
			admin.getName(),
			admin.getEmail(),
			admin.getPhoneNumber(),
			admin.getRole(),
			admin.getCreatedAt()
		);
	}
}