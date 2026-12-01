package com.na.project.domain.admin.dto.request;

import com.na.project.domain.admin.entity.AdminRole;

import jakarta.validation.constraints.NotNull;

public record AdminRoleChangeRequest(
	@NotNull(message = "변경할 권한이 입력되지 않았습니다.")
	AdminRole newRole
) {
}