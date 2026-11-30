package com.na.project.global.security.exception;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.na.project.global.exception.ErrorCode;
import com.na.project.global.exception.ErrorResponse;
import com.na.project.global.security.SecurityConst;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

	private final ObjectMapper objectMapper;

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
		AuthenticationException authException) throws IOException, ServletException {

		ErrorCode errorCode = (ErrorCode)request.getAttribute(SecurityConst.ERROR_CODE_ATTRIBUTE_NAME);
		if (errorCode == null) {
			errorCode = ErrorCode.REQUEST_UNAUTHORIZED;
		}

		response.setCharacterEncoding(StandardCharsets.UTF_8);
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setStatus(errorCode.getStatus().value());
		objectMapper.writeValue(response.getWriter(), ErrorResponse.of(errorCode));
	}
}