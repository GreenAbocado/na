package com.na.project.domain.admin.dto.response;

import java.time.LocalDateTime;

import com.na.project.domain.admin.entity.Admin;
import com.na.project.domain.admin.entity.AdminRole;
import com.na.project.domain.admin.entity.AdminStatus;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

// 슈퍼관리자의 관리자 단건 조회 응답
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class AdminDetailResponse {
	private final Long id;
	private final String email;
	private final String phoneNumber;
	private final AdminRole role;
	private final AdminStatus status;
	private final LocalDateTime createdAt;
	private final LocalDateTime deletedAt;

	public static AdminDetailResponse from(Admin admin) {
		return new AdminDetailResponse(
			admin.getId(),
			admin.getEmail(),
			admin.getPhoneNumber(),
			admin.getRole(),
			admin.getStatus(),
			admin.getCreatedAt(),
			admin.getDeletedAt()
		);
	}
}