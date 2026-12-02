package com.na.project.global.security.jwt;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.na.project.global.security.SecurityConst;

import io.jsonwebtoken.Claims;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public class JwtPayloadDto {
	private final Long id;
	private final GrantedAuthority authority;

	// hasRole()을 통한 인가를 수행하기 위해 ROLE_ prefix 추가
	// 검증을 이미 통과한 토큰은 서버가 ID, ROLE을 담아 발급한 것이므로 별도의 검증은 생략
	public static JwtPayloadDto from(Claims claims) {
		return new JwtPayloadDto(
			Long.parseLong(claims.getSubject()),
			new SimpleGrantedAuthority(SecurityConst.ROLE_PREFIX + claims.get(JwtConst.ROLE_CLAIM_NAME))
		);
	}
}