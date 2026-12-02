package com.na.project.global.security.interceptor;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.na.project.domain.admin.entity.AdminRole;
import com.na.project.domain.admin.entity.AdminStatus;
import com.na.project.domain.admin.repository.AdminRepository;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;
import com.na.project.global.security.SecurityConst;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/*
	관리자의 경우 대부분의 API가 서비스에 직접적으로 영향을 미침 (상품 생성, 다른 관리자 상태/역할 변경 등)
	-> 토큰 만료 전에 탈퇴/상태/역할 등이 변경돼도 기존 중요 API에 접근할 수 있다는 보안상 허점 존재

	관리자에 한해서 DB와 일치 여부를 조회하여 항상 최신 정보를 기반으로 인증/인가 수행
	AdminCheckInterceptor: 인증 객체의 정보를 기반으로 활성/삭제/권한을 확인하여 불일치할 경우 거절
	-> 필터는 이미 인증/인가로 복잡하여 따로 추가하지 않고 인터셉터로 분리

	관리자 API의 경우 일반 회원 API에 비해 트래픽이 적어 성능상 큰 문제는 없다고 가정
	-> 만일, 변경 필요시 조회 성능 최적화를 위해 redis 도입 여부 결정
*/

@Component
@RequiredArgsConstructor
public class AdminCheckInterceptor implements HandlerInterceptor {

	private final AdminRepository adminRepository;

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws
		Exception {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		Long id = (Long)(authentication.getPrincipal());
		AdminRole role = extractRole(authentication);

		if (!adminRepository.existsByIdAndStatusAndRoleAndDeletedAtIsNull(id, AdminStatus.ACTIVE, role)) {
			throw new CustomException(ErrorCode.REQUEST_ADMIN_JWT_CHANGED);
		}
		return true;
	}

	// 현재 서버에서 JWT 토큰에 권한은 항상 1개 존재
	private AdminRole extractRole(Authentication authentication) {
		String role =
			authentication.getAuthorities().stream()
				.findFirst().orElseThrow().getAuthority();

		return AdminRole.valueOf(role.substring(SecurityConst.ROLE_PREFIX.length()));
	}
}
