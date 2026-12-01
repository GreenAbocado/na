package com.na.project.domain.admin.dto.request;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AdminValidationConst {

	// 검증 제약
	public static final int NAME_MAX_LENGTH = 20;
	public static final String PHONE_REGEXP = "010\\d{8}";

	// 검증 예외 메시지
	public static final String NAME_INVALID_MSG = "이름이 입력되지 않았습니다.";
	public static final String NAME_SIZE_MSG = "이름을 " + NAME_MAX_LENGTH + "자 이내로 입력하세요.";

	public static final String PHONE_INVALID_MSG = "휴대폰 번호가 입력되지 않았습니다.";
	public static final String PHONE_FORMAT_MSG = "휴대폰 번호 형식이 유효하지 않습니다.";

}
