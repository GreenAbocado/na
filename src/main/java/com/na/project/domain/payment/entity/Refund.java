package com.na.project.domain.payment.entity;

import java.time.LocalDateTime;

import com.na.project.global.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "refunds")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Refund extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// 전액 환불만 지원 → 결제 1건당 환불 1건 (부분 환불 도전 시 unique 제거)
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "payment_id", nullable = false, unique = true)
	private Payment payment;

	@Column(nullable = false, length = 500)
	private String reason;

	// PG 취소 성공 후에만 생성하므로 항상 값이 있음
	@Column(name = "refunded_at", nullable = false)
	private LocalDateTime refundedAt;

	private Refund(Payment payment, String reason) {
		this.payment = payment;
		this.reason = reason;
		this.refundedAt = LocalDateTime.now();
	}

	public static Refund create(Payment payment, String reason) {
		return new Refund(payment, reason);
	}
}