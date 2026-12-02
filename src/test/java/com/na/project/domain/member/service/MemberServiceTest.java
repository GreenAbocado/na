package com.na.project.domain.member.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;
import static org.mockito.Mockito.*;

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

	// ---------- 회원가입 ----------

	@Test
	@DisplayName("회원가입 성공: 비밀번호를 암호화해서 저장한다")
	void signup_success() {
		MemberSignupRequest request =
			new MemberSignupRequest("홍길동", "hong@test.com", "test1234", "010-1111-1111");
		given(memberRepository.existsByEmail("hong@test.com")).willReturn(false);
		given(memberRepository.existsByPhoneNumber("010-1111-1111")).willReturn(false);
		given(passwordEncoder.encode("test1234")).willReturn("encoded-pw");

		memberService.signup(request);

		ArgumentCaptor<Member> captor = ArgumentCaptor.forClass(Member.class);
		verify(memberRepository).save(captor.capture());
		Member saved = captor.getValue();
		assertThat(saved.getEmail()).isEqualTo("hong@test.com");
		assertThat(saved.getPassword()).isEqualTo("encoded-pw");   // 원문이 아니라 암호화된 값
	}

	@Test
	@DisplayName("이메일이 중복이면 DUPLICATED_EMAIL이고 저장하지 않는다")
	void signup_duplicatedEmail() {
		MemberSignupRequest request =
			new MemberSignupRequest("홍길동", "hong@test.com", "test1234", "010-1111-1111");
		given(memberRepository.existsByEmail("hong@test.com")).willReturn(true);

		assertThatThrownBy(() -> memberService.signup(request))
			.isInstanceOf(CustomException.class)
			.extracting("errorCode").isEqualTo(ErrorCode.DUPLICATED_EMAIL);

		verify(memberRepository, never()).save(any());
	}

	@Test
	@DisplayName("전화번호가 중복이면 DUPLICATED_PHONE_NUMBER이고 저장하지 않는다")
	void signup_duplicatedPhone() {
		MemberSignupRequest request =
			new MemberSignupRequest("홍길동", "hong@test.com", "test1234", "010-1111-1111");
		given(memberRepository.existsByEmail("hong@test.com")).willReturn(false);
		given(memberRepository.existsByPhoneNumber("010-1111-1111")).willReturn(true);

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
		given(memberRepository.existsByPhoneNumber("010-2222-2222")).willReturn(false);

		MemberResponse response =
			memberService.update(MEMBER_ID, new MemberUpdateRequest("김철수", "010-2222-2222"));

		assertThat(response.name()).isEqualTo("김철수");
		assertThat(response.phoneNumber()).isEqualTo("010-2222-2222");
		assertThat(member.getName()).isEqualTo("김철수");
	}

	@Test
	@DisplayName("전화번호를 바꾸지 않으면 중복 검사를 하지 않는다")
	void update_samePhone_skipsDuplicateCheck() {
		givenActiveMember();

		memberService.update(MEMBER_ID, new MemberUpdateRequest("김철수", "010-1111-1111"));

		verify(memberRepository, never()).existsByPhoneNumber(anyString());
		assertThat(member.getName()).isEqualTo("김철수");
	}

	@Test
	@DisplayName("다른 회원이 쓰는 전화번호로 바꾸면 DUPLICATED_PHONE_NUMBER이고 값은 그대로다")
	void update_duplicatedPhone() {
		givenActiveMember();
		given(memberRepository.existsByPhoneNumber("010-2222-2222")).willReturn(true);

		assertThatThrownBy(() ->
			memberService.update(MEMBER_ID, new MemberUpdateRequest("김철수", "010-2222-2222")))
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
		given(passwordEncoder.matches("test1234", "encoded-old")).willReturn(true);
		given(passwordEncoder.encode("newpass5678")).willReturn("encoded-new");

		memberService.changePassword(MEMBER_ID, new MemberPasswordUpdateRequest("test1234", "newpass5678"));

		assertThat(member.getPassword()).isEqualTo("encoded-new");
	}

	@Test
	@DisplayName("현재 비밀번호가 틀리면 PASSWORD_MISMATCH이고 비밀번호는 그대로다")
	void changePassword_mismatch() {
		givenActiveMember();
		given(passwordEncoder.matches("wrong1234", "encoded-old")).willReturn(false);

		assertThatThrownBy(() ->
			memberService.changePassword(MEMBER_ID, new MemberPasswordUpdateRequest("wrong1234", "newpass5678")))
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