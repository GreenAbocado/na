package com.na.project.domain.admin.dto.response;

import com.na.project.domain.admin.entity.Admin;
import com.na.project.domain.admin.entity.AdminRole;
import com.na.project.domain.admin.entity.AdminStatus;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

// 슈퍼관리자의 전체 관리자 조회 응답
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class AdminSummaryResponse {
	private final Long id;
	private final String name;
	private final String email;
	private final AdminRole role;
	private final AdminStatus status;

	public static AdminSummaryResponse from(Admin admin) {
		return new AdminSummaryResponse(
			admin.getId(),
			admin.getName(),
			admin.getEmail(),
			admin.getRole(),
			admin.getStatus()
		);
	}
}