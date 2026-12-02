package com.na.project.domain.member.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MemberUpdateRequest(
	@NotBlank(message = "이름을 입력하세요")
	@Size(min = 2, max = 20, message = "이름은 2~20자여야 합니다")
	String name,

	@NotBlank(message = "전화번호를 입력하세요")
	@Size(max = 20, message = "전화번호는 20자 이내여야 합니다")
	@Pattern(
		regexp = "^010\\d{8}$",
		message = "전화번호는 01012345678 형식이어야 합니다"
	)
	String phoneNumber
) {
	public MemberUpdateRequest {
		phoneNumber = (phoneNumber == null) ? null : phoneNumber.trim().replace("-", "");
	}
}
