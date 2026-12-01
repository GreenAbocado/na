package com.na.project.domain.admin.dto.request;

import com.na.project.domain.admin.entity.AdminRole;

public record AdminRoleChangeRequest(
	AdminRole changeRole
) {
}