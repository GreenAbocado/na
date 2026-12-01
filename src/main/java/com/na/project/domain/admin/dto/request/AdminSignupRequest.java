package com.na.project.domain.admin.dto.request;

import static com.na.project.domain.admin.dto.request.AdminValidationConst.*;

import com.na.project.domain.admin.entity.AdminRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AdminSignupRequest(
	@NotBlank(message = NAME_INVALID_MSG)
	@Size(max = NAME_MAX_LENGTH, message = NAME_SIZE_MSG)
	String name,

	@NotBlank(message = "이메일이 입력되지 않았습니다.")
	@Email(message = "이메일 형식이 유효하지 않습니다.")
	@Size(max = 50, message = "이메일을 50자 이내로 입력하세요.")
	String email,

	@NotBlank(message = "비밀번호가 입력되지 않았습니다.")
	@Pattern(
		regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,16}$",
		message = "비밀번호는 영문, 숫자, 특수문자(@$!%*#?&)를 포함한 8-16자여야 합니다."
	)
	String password,

	@NotBlank(message = PHONE_INVALID_MSG)
	@Pattern(
		regexp = PHONE_REGEXP,
		message = PHONE_FORMAT_MSG
	)
	String phoneNumber,

	@NotNull(message = "관리자 권한이 입력되지 않았습니다.")
	AdminRole role
) {
	public AdminSignupRequest {
		name = (name == null) ? null : name.trim();
		email = (email == null) ? null : email.trim();
		phoneNumber = (phoneNumber == null) ? null : phoneNumber.trim().replace("-", "");
	}
}