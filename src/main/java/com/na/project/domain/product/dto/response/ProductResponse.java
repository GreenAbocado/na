package com.na.project.domain.product.dto.response;


import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 상품 조회 및 변경 결과 응답 DTO입니다.
 */
@Getter
@RequiredArgsConstructor
public class ProductResponse {

	private final Long id;
	private final String name;
	private final int price;
	private final int stock;
	private final String description;
}