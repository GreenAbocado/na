package com.na.project.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

// 로컬 전용 결제 테스트 페이지 허용 필터
@Configuration
@Profile("local")
public class LocalSecurityConfig {

	@Bean
	@Order(1)
	public SecurityFilterChain localStaticFilterChain(HttpSecurity http) throws Exception {
		http.securityMatcher("/payment-test/**");
		http.authorizeHttpRequests(auth ->
			auth.requestMatchers(HttpMethod.GET, "/payment-test/**").permitAll());
		return http.build();
	}
}