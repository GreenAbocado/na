package com.na.project.domain.cart.facade;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.na.project.domain.cart.dto.Request.AddCartItemRequest;
import com.na.project.domain.cart.entity.CartItem;
import com.na.project.domain.cart.service.CartItemService;
import com.na.project.domain.member.entity.Member;
import com.na.project.domain.member.service.MemberService;
import com.na.project.domain.product.entity.Product;
import com.na.project.domain.product.service.ProductService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CartItemFacade {

	private final CartItemService cartService;
	private final MemberService memberService;
	private final ProductService productService;

	@Transactional
	public Long addItem(Long memberId, AddCartItemRequest request) {
		Member member = memberService.findById(memberId);
		Product product = productService.findProductEntity(request.productId());
		CartItem cartItem = new CartItem(member, product, request.quantity());
		return cartService.addItem(cartItem);
	}

}