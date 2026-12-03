package com.na.project.global.config;

import static com.na.project.domain.admin.entity.AdminRole.*;
import static com.na.project.domain.member.MemberRole.*;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.na.project.global.security.jwt.JwtFilter;
import com.na.project.global.security.jwt.JwtUtil;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfig {

	private final AuthenticationEntryPoint authenticationEntryPoint;
	private final AccessDeniedHandler accessDeniedHandler;
	private final JwtUtil jwtUtil;

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

		// 관리자 권한별 인가는 메서드 기반으로 수행, 관리자도 회원 API에 접근 불가 (동일한 ID의 회원 API 접근 문제)
		http.authorizeHttpRequests(auth ->
			auth.requestMatchers(HttpMethod.POST, "/auth/admins/login", "/auth/members/login").permitAll()
				.requestMatchers(HttpMethod.POST, "/members/signup", "/admin/admins/signup").permitAll()
				.requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
				.requestMatchers(HttpMethod.GET, "/products", "/products/{id:\\d+}").permitAll()
				.requestMatchers(HttpMethod.POST, "/payments/webhook").permitAll()
				.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll() // 스웨거용
				.requestMatchers("/payment-test/**").denyAll()  // 테스트 파일 운영 서버 허용 여부에 따라 변경
				.requestMatchers("/admin/**").hasAnyRole(CS.name(), OPERATOR.name(), SUPER.name())
				.anyRequest().hasRole(MEMBER.name()));

		// JWT 기반으로 form, HttpBasic 관련 필터 불필요, 쿠키 사용 안하므로 csrf 비활성화, 무상태
		http.formLogin(AbstractHttpConfigurer::disable)
			.httpBasic(AbstractHttpConfigurer::disable)
			.csrf(AbstractHttpConfigurer::disable)
			.sessionManagement(session ->
				session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

		// 인증/인가 예외 핸들러 등록
		http.exceptionHandling(e ->
			e.authenticationEntryPoint(authenticationEntryPoint)
				.accessDeniedHandler(accessDeniedHandler));

		http.addFilterBefore(new JwtFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}