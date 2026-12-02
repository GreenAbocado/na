package com.na.project.domain.member.service;

import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.na.project.domain.member.dto.MemberPasswordUpdateRequest;
import com.na.project.domain.member.dto.MemberResponse;
import com.na.project.domain.member.dto.MemberSignupRequest;
import com.na.project.domain.member.dto.MemberUpdateRequest;
import com.na.project.domain.member.entity.Member;
import com.na.project.domain.member.repository.MemberRepository;
import com.na.project.global.dto.PageResponse;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MemberService {

	private final MemberRepository memberRepository;
	private final PasswordEncoder passwordEncoder;

	@Transactional
	public void signup(MemberSignupRequest request) {
		if (memberRepository.existsByEmail(request.email())) {
			throw new CustomException(ErrorCode.DUPLICATED_EMAIL);
		}
		if (memberRepository.existsByPhoneNumber(request.phoneNumber())) {
			throw new CustomException(ErrorCode.DUPLICATED_PHONE_NUMBER);
		}

		Member member = new Member(
			request.name(),
			request.email(),
			passwordEncoder.encode(request.password()),
			request.phoneNumber()
		);
		memberRepository.save(member);
	}

	@Transactional(readOnly = true)
	public MemberResponse getMe(Long memberId) {
		return MemberResponse.from(findActiveMember(memberId));
	}

	@Transactional
	public MemberResponse update(Long memberId, MemberUpdateRequest request) {
		Member member = findActiveMember(memberId);

		boolean phoneChanged = !member.getPhoneNumber().equals(request.phoneNumber());
		if (phoneChanged && memberRepository.existsByPhoneNumber(request.phoneNumber())) {
			throw new CustomException(ErrorCode.DUPLICATED_PHONE_NUMBER);
		}

		member.update(request.name(), request.phoneNumber());
		return MemberResponse.from(member);
	}

	@Transactional
	public void delete(Long memberId) {
		findActiveMember(memberId).delete();
	}

	@Transactional(readOnly = true)
	public MemberResponse getMember(Long memberId) {
		return MemberResponse.from(findActiveMember(memberId));
	}

	@Transactional(readOnly = true)
	public PageResponse<MemberResponse> getMembers(Pageable pageable) {
		return PageResponse.from(
			memberRepository.findAllByDeletedAtIsNull(pageable).map(MemberResponse::from)
		);
	}

	private Member findActiveMember(Long memberId) {
		return memberRepository.findByIdAndDeletedAtIsNull(memberId)
			.orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));
	}

	@Transactional
	public void changePassword(Long memberId, MemberPasswordUpdateRequest request) {
		Member member = findActiveMember(memberId);

		if (!passwordEncoder.matches(request.currentPassword(), member.getPassword())) {
			throw new CustomException(ErrorCode.PASSWORD_MISMATCH);
		}

		member.changePassword(passwordEncoder.encode(request.newPassword()));
	}

	@Transactional(readOnly = true)
	public Member findById(Long memberId) {
		return findActiveMember(memberId);
	}
}