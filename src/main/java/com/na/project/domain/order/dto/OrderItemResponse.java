package com.na.project.domain.order.dto;

public record OrderItemResponse(
	String productName,
	int orderPrice,
	int quantity
) {}

