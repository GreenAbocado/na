package com.na.project.domain.member.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MemberUpdateRequest(

	@NotBlank
	@Size(max = 20)
	String name,

	@NotBlank
	@Pattern(regexp = "^01[0-9]-?\\d{3,4}-?\\d{4}$")
	String phoneNumber
) {
}