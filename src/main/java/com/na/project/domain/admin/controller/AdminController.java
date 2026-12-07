package com.na.project.domain.admin.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.na.project.domain.admin.dto.request.AdminPasswordUpdateRequest;
import com.na.project.domain.admin.dto.request.AdminProfileUpdateRequest;
import com.na.project.domain.admin.dto.request.AdminRoleChangeRequest;
import com.na.project.domain.admin.dto.request.AdminSearchRequest;
import com.na.project.domain.admin.dto.request.AdminSignupRequest;
import com.na.project.domain.admin.dto.request.AdminStatusChangeRequest;
import com.na.project.domain.admin.dto.response.AdminDetailResponse;
import com.na.project.domain.admin.dto.response.AdminMeResponse;
import com.na.project.domain.admin.dto.response.AdminSummaryResponse;
import com.na.project.domain.admin.service.AdminService;
import com.na.project.global.dto.PageResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

/**
 * 관리자 리소스 컨트롤러
 *
 * <p> 관리자의 경우, 서비스에 영향을 미치는 로직 다수 존재하기에 토큰 유효성 검증 사전에 진행
 * <p> {@link com.na.project.global.security.interceptor.AdminCheckInterceptor}에서 DB와 JWT가 일치하는 경우에만 접근 가능
 */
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

	@GetMapping("/me")
	public ResponseEntity<AdminMeResponse> getMe(@AuthenticationPrincipal Long adminId) {
		return ResponseEntity.ok().body(adminService.getMe(adminId));
	}

	@PreAuthorize("hasRole('SUPER')")
	@GetMapping
	public ResponseEntity<PageResponse<AdminSummaryResponse>> getAll(
		@Valid @ModelAttribute AdminSearchRequest request) {
		return ResponseEntity.ok().body(adminService.getAll(request));
	}

	@PreAuthorize("hasRole('SUPER')")
	@GetMapping("/{adminId}")
	public ResponseEntity<AdminDetailResponse> getOne(@Positive @PathVariable Long adminId) {
		return ResponseEntity.ok().body(adminService.getOne(adminId));
	}

	@PutMapping("/me/profile")
	public ResponseEntity<AdminMeResponse> updateProfile(@AuthenticationPrincipal Long adminId,
		@Valid @RequestBody AdminProfileUpdateRequest request) {
		return ResponseEntity.ok().body(adminService.updateProfile(adminId, request));
	}

	@PatchMapping("/me/password")
	public ResponseEntity<Void> updatePassword(@AuthenticationPrincipal Long adminId,
		@Valid @RequestBody AdminPasswordUpdateRequest request) {
		adminService.updatePassword(adminId, request);
		return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
	}

	@DeleteMapping("/me")
	public ResponseEntity<Void> deleteMe(@AuthenticationPrincipal Long adminId) {
		adminService.deleteMe(adminId);
		return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
	}

	@PreAuthorize("hasRole('SUPER')")
	@PutMapping("/{adminId}/role")
	public ResponseEntity<AdminDetailResponse> changeRole(@PathVariable Long adminId,
		@RequestBody AdminRoleChangeRequest request) {
		return ResponseEntity.ok().body(adminService.changeRole(adminId, request));
	}

	@PreAuthorize("hasRole('SUPER')")
	@PutMapping("/{adminId}/status")
	public ResponseEntity<AdminDetailResponse> changeStatus(@PathVariable Long adminId,
		@RequestBody AdminStatusChangeRequest request) {
		return ResponseEntity.ok().body(adminService.changeStatus(adminId, request));
	}

	@PreAuthorize("hasRole('SUPER')")
	@PostMapping("/{adminId}/approval")
	public ResponseEntity<AdminDetailResponse> approve(@PathVariable Long adminId) {
		return ResponseEntity.ok().body(adminService.approve(adminId));
	}

	@PreAuthorize("hasRole('SUPER')")
	@PostMapping("/{adminId}/rejection")
	public ResponseEntity<AdminDetailResponse> reject(@PathVariable Long adminId) {
		return ResponseEntity.ok().body(adminService.reject(adminId));
	}
}