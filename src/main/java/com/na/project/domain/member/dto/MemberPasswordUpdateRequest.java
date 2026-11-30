package com.na.project.domain.member.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MemberPasswordUpdateRequest(
	@NotBlank(message = "현재 비밀번호를 입력하세요")
	String currentPassword,

	@NotBlank(message = "새 비밀번호를 입력하세요")
	@Size(min = 4, max = 100, message = "비밀번호는 4자 이상 100자 이하여야 합니다")
	@Pattern(
		regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$",
		message = "비밀번호는 영문과 숫자를 각각 1자 이상 포함해야 합니다"
	)
	String newPassword
) {
}