package com.na.project.domain.admin.dto.request;

import static com.na.project.domain.admin.dto.request.AdminValidationConst.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AdminProfileUpdateRequest(

	@NotBlank(message = NAME_INVALID_MSG)
	@Size(max = NAME_MAX_LENGTH, message = NAME_SIZE_MSG)
	String name,

	@NotBlank(message = PHONE_INVALID_MSG)
	@Pattern(
		regexp = PHONE_REGEXP,
		message = PHONE_FORMAT_MSG
	)
	String phoneNumber
) {
	public AdminProfileUpdateRequest {
		name = (name == null) ? null : name.trim();
		phoneNumber = (phoneNumber == null) ? null : phoneNumber.trim().replace("-", "");
	}
}
