package com.na.project.domain.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthLoginRequest(
	@NotBlank(message = "유효하지 않은 이메일입니다.")
	String email,
	@NotBlank(message = "유효하지 않은 비밀번호입니다.")
	String password
) {
}