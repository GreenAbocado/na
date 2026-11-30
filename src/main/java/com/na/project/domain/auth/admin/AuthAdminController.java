package com.na.project.domain.auth.admin;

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
@RequestMapping("/auth/admins")
public class AuthAdminController {

	private final AuthAdminService authService;

	@PostMapping("/login")
	public ResponseEntity<AuthLoginResponse> login(@Valid @RequestBody AuthLoginRequest request) {
		return ResponseEntity.ok().body(authService.login(request));
	}
}