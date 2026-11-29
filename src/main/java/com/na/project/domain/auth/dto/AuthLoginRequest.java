package com.na.project.domain.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthLoginRequest(
	@NotBlank(message = "이메일이 입력되지 않았습니다.")
	String email,
	@NotBlank(message = "비밀번호가 입력되지 않았습니다.")
	String password
) {
	public AuthLoginRequest {
		email = (email == null) ? null : email.trim();
	}
}