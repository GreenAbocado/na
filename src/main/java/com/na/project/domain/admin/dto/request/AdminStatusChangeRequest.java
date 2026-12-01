package com.na.project.domain.admin.dto.request;

import com.na.project.domain.admin.entity.AdminStatus;

public record AdminStatusChangeRequest(
	AdminStatus status
) {
}
