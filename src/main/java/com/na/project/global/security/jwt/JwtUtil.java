package com.na.project.global.security.jwt;

import java.time.Duration;
import java.util.Base64;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

	private final SecretKey key;
	private final Duration expireTime;
	private final JwtParser jwtParser;

	public JwtUtil(JwtProperties jwtProperties) {
		this.key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(jwtProperties.secret()));
		this.expireTime = jwtProperties.expire();
		this.jwtParser = Jwts.parser().verifyWith(key).build();
	}

	// Bearer 없는 순수 토큰만 반환. 클라가 붙이거나 포스트맨에서 Bearer Token 타입 선택 필수
	public String generateToken(Long id, String role) {
		Date now = new Date();
		return Jwts.builder()
			.subject(id.toString())
			.claim(JwtConst.ROLE_CLAIM_NAME, role)
			.issuedAt(now)
			.expiration(new Date(now.getTime() + expireTime.toMillis()))
			.signWith(key)
			.compact();
	}

	public JwtPayloadDto parse(String token) {
		return JwtPayloadDto.from(
			jwtParser.parseSignedClaims(token).getPayload()
		);
	}
}