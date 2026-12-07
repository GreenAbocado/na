package com.na.project.domain.product.dto;


import com.na.project.domain.product.entity.ProductStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 상품 조회 및 변경 결과 응답 DTO입니다.
 */
public record ProductResponse(
	Long id,
	String name,
	int price,
	int stock,
	String description,
	ProductStatus status
) {
}