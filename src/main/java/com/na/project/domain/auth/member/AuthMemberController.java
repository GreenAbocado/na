package com.na.project.domain.auth.member;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.na.project.domain.auth.dto.AuthLoginRequest;
import com.na.project.domain.auth.dto.AuthLoginResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth/members")
public class AuthMemberController {

	private final AuthMemberService authService;

	@PostMapping("/login")
	public ResponseEntity<AuthLoginResponse> login(@Valid @RequestBody AuthLoginRequest request) {
		return ResponseEntity.ok().body(authService.login(request));
	}
}