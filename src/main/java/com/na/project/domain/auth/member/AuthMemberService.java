package com.na.project.domain.auth.member;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.na.project.domain.auth.dto.AuthLoginRequest;
import com.na.project.domain.auth.dto.AuthLoginResponse;
import com.na.project.domain.member.MemberRole;
import com.na.project.domain.member.entity.Member;
import com.na.project.domain.member.repository.MemberRepository;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;
import com.na.project.global.security.jwt.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthMemberService {

	private final PasswordEncoder passwordEncoder;
	private final MemberRepository memberRepository;
	private final JwtUtil jwtUtil;

	@Transactional(readOnly = true)
	public AuthLoginResponse login(AuthLoginRequest request) {
		Member member = memberRepository.findByEmailAndDeletedAtIsNull(request.email())
			.orElseThrow(() -> new CustomException(ErrorCode.LOGIN_FAILED));

		if (!passwordEncoder.matches(request.password(), member.getPassword())) {
			throw new CustomException(ErrorCode.LOGIN_FAILED);
		}

		return new AuthLoginResponse(jwtUtil.generateToken(member.getId(), MemberRole.MEMBER.name()));
	}
}