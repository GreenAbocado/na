package com.na.project.domain.member.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.na.project.domain.member.dto.MemberPasswordUpdateRequest;
import com.na.project.domain.member.dto.MemberResponse;
import com.na.project.domain.member.dto.MemberSignupRequest;
import com.na.project.domain.member.dto.MemberUpdateRequest;
import com.na.project.domain.member.service.MemberService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/members")
@RequiredArgsConstructor
public class MemberController {

	private final MemberService memberService;

	@PostMapping("/signup")
	public ResponseEntity<Void> signup(@Valid @RequestBody MemberSignupRequest request) {
		memberService.signup(request);
		return ResponseEntity.status(HttpStatus.CREATED).build();
	}

	@GetMapping("/me")
	public ResponseEntity<MemberResponse> me(@AuthenticationPrincipal Long memberId) {
		return ResponseEntity.ok(memberService.getMe(memberId));
	}

	@PutMapping("/me/profile")
	public ResponseEntity<MemberResponse> update(
		@AuthenticationPrincipal Long memberId,
		@Valid @RequestBody MemberUpdateRequest request) {
		return ResponseEntity.ok(memberService.update(memberId, request));
	}

	@DeleteMapping("/me")
	public ResponseEntity<Void> delete(@AuthenticationPrincipal Long memberId) {
		memberService.delete(memberId);
		return ResponseEntity.noContent().build();
	}

	@PatchMapping("/me/password")
	public ResponseEntity<Void> changePassword(
		@AuthenticationPrincipal Long memberId,
		@Valid @RequestBody MemberPasswordUpdateRequest request) {
		memberService.changePassword(memberId, request);
		return ResponseEntity.noContent().build();
	}

}