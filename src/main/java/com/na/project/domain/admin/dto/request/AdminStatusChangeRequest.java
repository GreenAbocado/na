package com.na.project.domain.admin.dto.request;

import com.na.project.domain.admin.entity.AdminStatus;

import jakarta.validation.constraints.NotNull;

public record AdminStatusChangeRequest(
	@NotNull(message = "변경할 상태가 입력되지 않았습니다.")
	AdminStatus newStatus
) {
}
