package com.na.project.domain.cart.entity;

import com.na.project.domain.member.entity.Member;
import com.na.project.domain.product.entity.Product;
import com.na.project.global.entity.BaseEntity;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cart_items", uniqueConstraints = {
	@UniqueConstraint(columnNames = {"member_id", "product_id"})})
@Getter
@NoArgsConstructor
public class CartItem extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "member_id", nullable = false)
	private Member member;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	@Column(nullable = false, columnDefinition = "int UNSIGNED DEFAULT 1")
	private int quantity = 1;

	public CartItem(Member member, Product product, int quantity) {
		this.member = member;
		this.product = product;
		validateQuantity(quantity);
		this.quantity = quantity;
	}

	public Long getMemberId() {
		return member.getId();
	}

	public Long getProductId() {
		return product.getId();
	}

	public void addQuantity(int quantity) {
		validateQuantity(quantity);
		this.quantity += quantity;
	}

	public void changeQuantity(int quantity) {
		validateQuantity(quantity);
		this.quantity = quantity;
	}

	private void validateQuantity(int quantity) {
		if (quantity < 1) {
			throw new CustomException(ErrorCode.CART_ITEM_INVALID_QUANTITY);
		}
	}
}
