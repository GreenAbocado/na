package com.na.project.domain.admin.dto.request;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AdminValidationConst {

	// 검증 제약
	public static final int NAME_MAX_LENGTH = 20;
	public static final String PHONE_REGEXP = "010\\d{8}";

	public static final String PASSWORD_REGEXP = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,16}$";

	// 검증 예외 메시지
	public static final String NAME_INVALID_MSG = "이름이 입력되지 않았습니다.";
	public static final String NAME_SIZE_MSG = "이름을 " + NAME_MAX_LENGTH + "자 이내로 입력하세요.";

	public static final String PHONE_INVALID_MSG = "휴대폰 번호가 입력되지 않았습니다.";
	public static final String PHONE_FORMAT_MSG = "휴대폰 번호 형식이 유효하지 않습니다.";

	public static final String PASSWORD_INVALID_MSG = "비밀번호가 입력되지 않았습니다.";
	public static final String PASSWORD_FORMAT_MSG = "비밀번호는 영문, 숫자, 특수문자(@$!%*#?&)를 포함한 8-16자여야 합니다.";
}
