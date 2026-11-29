package com.na.project.global.security.jwt;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.na.project.global.exception.ErrorCode;
import com.na.project.global.security.SecurityConst;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
public class JwtFilter extends OncePerRequestFilter {

	private static final String BEARER_PREFIX = "Bearer ";
	private final JwtUtil jwtUtil;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
		FilterChain filterChain) throws ServletException, IOException {

		String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

		// 토큰 없으면 통과. 보호 API의 경우 이후 AuthorizationFilter에서 거부
		if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
			filterChain.doFilter(request, response);
			return;
		}
		String token = authorizationHeader.substring(BEARER_PREFIX.length());

		// JWT 검증 실패 시 인증 객체를 저장하지 않음 → 보호 API는 AuthenticationEntryPoint에서 응답
		try {
			setSecurityContext(token);

		} catch (ExpiredJwtException e) {  // 만료 시 따로 응답에 사용할 에러코드 저장. (CustomAuthenticationEntryPoint에서 사용)
			request.setAttribute(SecurityConst.ERROR_CODE_ATTRIBUTE_NAME, ErrorCode.REQUEST_JWT_EXPIRED);

		} catch (JwtException | IllegalArgumentException e) {  // 공백일 경우 IllegalArgumentException
			log.warn("[{} {}] {}", request.getMethod(), request.getRequestURI(), e.getClass().getSimpleName());
		}

		filterChain.doFilter(request, response);
	}

	private void setSecurityContext(String token) {
		JwtPayloadDto payload = jwtUtil.parse(token);

		Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
			payload.getId(), null, List.of(payload.getAuthority()));

		SecurityContextHolder.getContext().setAuthentication(authentication);
	}
}