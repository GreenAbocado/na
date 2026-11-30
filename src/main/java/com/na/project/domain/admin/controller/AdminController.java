package com.na.project.domain.admin.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.na.project.domain.admin.dto.request.AdminSignupRequest;
import com.na.project.domain.admin.service.AdminService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/admins")
public class AdminController {
	private final AdminService adminService;

	@PostMapping("/signup")
	public ResponseEntity<Void> register(@Valid @RequestBody AdminSignupRequest request) {
		adminService.register(request);
		return ResponseEntity.status(HttpStatus.CREATED).build();
	}
}