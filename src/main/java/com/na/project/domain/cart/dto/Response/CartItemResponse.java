package com.na.project.domain.cart.dto.Response;


public record CartItemResponse(
	Long id,
	Long productId,
	String productName,
	int price,
	int quantity,
	int stock
) {
}