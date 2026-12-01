package com.na.project.domain.cart.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.web.bind.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.na.project.domain.cart.dto.Request.AddCartItemRequest;
import com.na.project.domain.cart.dto.Response.AddCartItemResponse;
import com.na.project.domain.cart.dto.Response.CartItemResponse;
import com.na.project.domain.cart.facade.CartItemFacade;
import com.na.project.domain.cart.service.CartItemService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartItemController {

	private final CartItemFacade cartItemFacade;
	private final CartItemService cartItemService;

	@PostMapping("/items")
	public ResponseEntity<AddCartItemResponse> addItem(@AuthenticationPrincipal Long memberId,
		@Valid @RequestBody AddCartItemRequest request) {
		Long cartItemId = cartItemFacade.addItem(memberId, request);
		return ResponseEntity.ok(new AddCartItemResponse(cartItemId));
	}
}
