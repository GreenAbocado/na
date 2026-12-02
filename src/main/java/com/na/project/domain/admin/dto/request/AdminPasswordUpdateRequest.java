package com.na.project.domain.admin.dto.request;

import static com.na.project.domain.admin.dto.request.AdminValidationConst.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AdminPasswordUpdateRequest(

	@NotBlank(message = PASSWORD_INVALID_MSG)
	String currentPassword,

	@NotBlank(message = PASSWORD_INVALID_MSG)
	@Pattern(
		regexp = PASSWORD_REGEXP,
		message = PASSWORD_FORMAT_MSG
	)
	String newPassword
) {
}