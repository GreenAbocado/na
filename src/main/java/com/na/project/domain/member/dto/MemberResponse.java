package com.na.project.domain.member.dto;

import java.time.LocalDateTime;

import com.na.project.domain.member.entity.Member;

public record MemberResponse(
	Long id,
	String name,
	String email,
	String phoneNumber,
	LocalDateTime createdAt,
	LocalDateTime updatedAt
) {
	public static MemberResponse from(Member member) {
		return new MemberResponse(
			member.getId(),
			member.getName(),
			member.getEmail(),
			member.getPhoneNumber(),
			member.getCreatedAt(),
			member.getUpdatedAt()
		);
	}
}