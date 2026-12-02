package com.na.project.domain.member.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.na.project.domain.member.dto.MemberResponse;
import com.na.project.domain.member.service.MemberService;
import com.na.project.global.dto.PageResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin/members")
@PreAuthorize("hasAnyRole('SUPER', 'CS')")
@RequiredArgsConstructor
public class AdminMemberController {

	private final MemberService memberService;

	// 고객 전체 조회 (관리자 API)
	@GetMapping
	public ResponseEntity<PageResponse<MemberResponse>> getMembers(
		@PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
		return ResponseEntity.ok(memberService.getMembers(pageable));
	}

	// 고객 단건 조회 (관리자 API)
	@GetMapping("/{memberId}")
	public ResponseEntity<MemberResponse> getMember(@PathVariable Long memberId) {
		return ResponseEntity.ok(memberService.getMember(memberId));
	}
}