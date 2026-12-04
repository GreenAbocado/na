package com.na.project.domain.member.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.na.project.domain.member.dto.MemberPasswordUpdateRequest;
import com.na.project.domain.member.dto.MemberResponse;
import com.na.project.domain.member.dto.MemberSignupRequest;
import com.na.project.domain.member.dto.MemberUpdateRequest;
import com.na.project.domain.member.entity.Member;
import com.na.project.domain.member.repository.MemberRepository;
import com.na.project.global.dto.PageResponse;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

	private static final Long MEMBER_ID = 1L;

	@Mock
	MemberRepository memberRepository;
	@Mock
	PasswordEncoder passwordEncoder;
	@InjectMocks
	MemberService memberService;

	private Member member;

	@BeforeEach
	void setUp() {
		member = new Member("홍길동", "hong@test.com", "encoded-old", "010-1111-1111");
		ReflectionTestUtils.setField(member, "id", MEMBER_ID);
	}

	private void givenActiveMember() {
		given(memberRepository.findByIdAndDeletedAtIsNull(MEMBER_ID)).willReturn(Optional.of(member));
	}

	private void givenNoActiveMember() {
		given(memberRepository.findByIdAndDeletedAtIsNull(MEMBER_ID)).willReturn(Optional.empty());
	}

	// 변경: 요청 객체를 만드는 곳을 한 군데로 모았다
	private MemberSignupRequest signupRequest() {
		return new MemberSignupRequest("홍길동", "hong@test.com", "test1234", "010-1111-1111");
	}

	// ---------- 회원가입 ----------

	@Test
	@DisplayName("회원가입 성공: 비밀번호를 암호화해서 저장한다")
	void signup_success() {
		MemberSignupRequest request = signupRequest();
		// 변경: 스텁 조건을 고정 문자열이 아니라 요청 객체의 값으로 지정한다
		given(memberRepository.existsByEmail(request.email())).willReturn(false);
		given(memberRepository.existsByPhoneNumber(request.phoneNumber())).willReturn(false);
		given(passwordEncoder.encode(request.password())).willReturn("encoded-pw");

		memberService.signup(request);

		ArgumentCaptor<Member> captor = ArgumentCaptor.forClass(Member.class);
		verify(memberRepository).save(captor.capture());
		Member saved = captor.getValue();
		assertThat(saved.getEmail()).isEqualTo(request.email());   // 변경
		assertThat(saved.getPassword()).isEqualTo("encoded-pw");   // 원문이 아니라 암호화된 값
	}

	@Test
	@DisplayName("이메일이 중복이면 DUPLICATED_EMAIL이고 저장하지 않는다")
	void signup_duplicatedEmail() {
		MemberSignupRequest request = signupRequest();
		given(memberRepository.existsByEmail(request.email())).willReturn(true);   // 변경

		assertThatThrownBy(() -> memberService.signup(request))
			.isInstanceOf(CustomException.class)
			.extracting("errorCode").isEqualTo(ErrorCode.DUPLICATED_EMAIL);

		verify(memberRepository, never()).save(any());
	}

	@Test
	@DisplayName("전화번호가 중복이면 DUPLICATED_PHONE_NUMBER이고 저장하지 않는다")
	void signup_duplicatedPhone() {
		MemberSignupRequest request = signupRequest();
		given(memberRepository.existsByEmail(request.email())).willReturn(false);              // 변경
		given(memberRepository.existsByPhoneNumber(request.phoneNumber())).willReturn(true);   // 변경

		assertThatThrownBy(() -> memberService.signup(request))
			.isInstanceOf(CustomException.class)
			.extracting("errorCode").isEqualTo(ErrorCode.DUPLICATED_PHONE_NUMBER);

		verify(memberRepository, never()).save(any());
	}

	// ---------- 본인 조회 ----------

	@Test
	@DisplayName("본인 조회 성공")
	void getMe_success() {
		givenActiveMember();

		MemberResponse response = memberService.getMe(MEMBER_ID);

		assertThat(response.id()).isEqualTo(MEMBER_ID);
		assertThat(response.name()).isEqualTo("홍길동");
		assertThat(response.email()).isEqualTo("hong@test.com");
		assertThat(response.phoneNumber()).isEqualTo("010-1111-1111");
	}

	@Test
	@DisplayName("탈퇴했거나 없는 회원이면 MEMBER_NOT_FOUND")
	void getMe_notFound() {
		givenNoActiveMember();

		assertThatThrownBy(() -> memberService.getMe(MEMBER_ID))
			.isInstanceOf(CustomException.class)
			.extracting("errorCode").isEqualTo(ErrorCode.MEMBER_NOT_FOUND);
	}

	// ---------- 본인 수정 ----------

	@Test
	@DisplayName("수정 성공: 이름과 전화번호가 바뀐다")
	void update_success() {
		givenActiveMember();
		MemberUpdateRequest request = new MemberUpdateRequest("김철수", "010-2222-2222");
		given(memberRepository.existsByPhoneNumber(request.phoneNumber())).willReturn(false);   // 변경

		MemberResponse response = memberService.update(MEMBER_ID, request);

		assertThat(response.name()).isEqualTo(request.name());                  // 변경
		assertThat(response.phoneNumber()).isEqualTo(request.phoneNumber());    // 변경
		assertThat(member.getName()).isEqualTo(request.name());                 // 변경
	}

	@Test
	@DisplayName("전화번호를 바꾸지 않으면 중복 검사를 하지 않는다")
	void update_samePhone_skipsDuplicateCheck() {
		givenActiveMember();
		MemberUpdateRequest request = new MemberUpdateRequest("김철수", "010-1111-1111");
		// 변경: 요청의 전화번호가 회원의 현재 전화번호와 같은 상황을 만든다
		ReflectionTestUtils.setField(member, "phoneNumber", request.phoneNumber());

		memberService.update(MEMBER_ID, request);

		verify(memberRepository, never()).existsByPhoneNumber(anyString());
		assertThat(member.getName()).isEqualTo(request.name());   // 변경
	}

	@Test
	@DisplayName("다른 회원이 쓰는 전화번호로 바꾸면 DUPLICATED_PHONE_NUMBER이고 값은 그대로다")
	void update_duplicatedPhone() {
		givenActiveMember();
		MemberUpdateRequest request = new MemberUpdateRequest("김철수", "010-2222-2222");
		given(memberRepository.existsByPhoneNumber(request.phoneNumber())).willReturn(true);   // 변경

		assertThatThrownBy(() -> memberService.update(MEMBER_ID, request))
			.isInstanceOf(CustomException.class)
			.extracting("errorCode").isEqualTo(ErrorCode.DUPLICATED_PHONE_NUMBER);

		assertThat(member.getName()).isEqualTo("홍길동");
		assertThat(member.getPhoneNumber()).isEqualTo("010-1111-1111");
	}

	@Test
	@DisplayName("수정할 회원이 없으면 MEMBER_NOT_FOUND")
	void update_notFound() {
		givenNoActiveMember();

		assertThatThrownBy(() ->
			memberService.update(MEMBER_ID, new MemberUpdateRequest("김철수", "010-2222-2222")))
			.isInstanceOf(CustomException.class)
			.extracting("errorCode").isEqualTo(ErrorCode.MEMBER_NOT_FOUND);
	}

	// ---------- 비밀번호 변경 ----------

	@Test
	@DisplayName("비밀번호 변경 성공: 새 비밀번호를 암호화해서 저장한다")
	void changePassword_success() {
		givenActiveMember();
		MemberPasswordUpdateRequest request = new MemberPasswordUpdateRequest("test1234", "newpass5678");
		given(passwordEncoder.matches(request.currentPassword(), "encoded-old")).willReturn(true);   // 변경
		given(passwordEncoder.encode(request.newPassword())).willReturn("encoded-new");              // 변경

		memberService.changePassword(MEMBER_ID, request);

		assertThat(member.getPassword()).isEqualTo("encoded-new");
	}

	@Test
	@DisplayName("현재 비밀번호가 틀리면 PASSWORD_MISMATCH이고 비밀번호는 그대로다")
	void changePassword_mismatch() {
		givenActiveMember();
		MemberPasswordUpdateRequest request = new MemberPasswordUpdateRequest("wrong1234", "newpass5678");
		given(passwordEncoder.matches(request.currentPassword(), "encoded-old")).willReturn(false);   // 변경

		assertThatThrownBy(() -> memberService.changePassword(MEMBER_ID, request))
			.isInstanceOf(CustomException.class)
			.extracting("errorCode").isEqualTo(ErrorCode.PASSWORD_MISMATCH);

		verify(passwordEncoder, never()).encode(anyString());
		assertThat(member.getPassword()).isEqualTo("encoded-old");
	}

	// ---------- 탈퇴 (soft delete) ----------

	@Test
	@DisplayName("탈퇴하면 행을 지우지 않고 deletedAt만 채운다")
	void delete_success() {
		givenActiveMember();

		memberService.delete(MEMBER_ID);

		assertThat(member.getDeletedAt()).isNotNull();
		verify(memberRepository, never()).delete(any());   // 실제 삭제가 아님
	}

	@Test
	@DisplayName("이미 탈퇴했거나 없는 회원이면 MEMBER_NOT_FOUND")
	void delete_notFound() {
		givenNoActiveMember();

		assertThatThrownBy(() -> memberService.delete(MEMBER_ID))
			.isInstanceOf(CustomException.class)
			.extracting("errorCode").isEqualTo(ErrorCode.MEMBER_NOT_FOUND);
	}

	// ---------- 관리자용 조회 ----------

	@Test
	@DisplayName("관리자 단건 조회 성공")
	void getMember_success() {
		givenActiveMember();

		MemberResponse response = memberService.getMember(MEMBER_ID);

		assertThat(response.id()).isEqualTo(MEMBER_ID);
		assertThat(response.email()).isEqualTo("hong@test.com");
	}

	@Test
	@DisplayName("관리자 전체 조회: PageResponse로 감싸서 돌려준다")
	void getMembers_success() {
		Pageable pageable = PageRequest.of(0, 10);
		given(memberRepository.findAllByDeletedAtIsNull(pageable))
			.willReturn(new PageImpl<>(List.of(member), pageable, 1));

		PageResponse<MemberResponse> response = memberService.getMembers(pageable);

		assertThat(response.getContents()).hasSize(1);
		assertThat(response.getContents().get(0).email()).isEqualTo("hong@test.com");
		assertThat(response.getTotalElements()).isEqualTo(1);
		assertThat(response.getCurrentPage()).isZero();
		assertThat(response.getPageSize()).isEqualTo(10);
	}
}