package com.na.project.domain.order.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.bind.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.na.project.domain.order.dto.OrderCheckoutRequest;
import com.na.project.domain.order.dto.OrderCheckoutResponse;
import com.na.project.domain.order.dto.OrderResponse;
import com.na.project.domain.order.facade.OrderFacade;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderFacade orderFacade;

	@PostMapping("checkout")
	public ResponseEntity<OrderCheckoutResponse> createOrder(
		@AuthenticationPrincipal Long memberId,
		@Valid @RequestBody OrderCheckoutRequest request
	) {
		OrderCheckoutResponse response = orderFacade.createOrder(memberId, request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping
	public ResponseEntity<List<OrderResponse>> getOrders(
		@AuthenticationPrincipal Long memberId
	) {
		List<OrderResponse> response = orderFacade.getOrders(memberId);
		return ResponseEntity.ok(response);
	}

	@GetMapping("/{orderId}")
	public ResponseEntity<OrderResponse> getOrder(
		@AuthenticationPrincipal Long memberId,
		@PathVariable Long orderId
	) {
		OrderResponse response = orderFacade.getOrder(memberId, orderId);
		return ResponseEntity.ok(response);
	}

	@PatchMapping("/{orderId}/cancel")
	public ResponseEntity<Void> cancelOrder(
		@AuthenticationPrincipal Long memberId,
		@PathVariable Long orderId
	) {
		orderFacade.cancelOrder(memberId, orderId);
		return ResponseEntity.ok().build();
	}
}