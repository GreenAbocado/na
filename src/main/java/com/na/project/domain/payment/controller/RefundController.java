package com.na.project.domain.payment.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.na.project.domain.payment.dto.PaymentCancelRequest;
import com.na.project.domain.payment.dto.PaymentCancelResponse;
import com.na.project.domain.payment.service.RefundFacade;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class RefundController {

	private final RefundFacade refundFacade;

	@PostMapping("/{portonePaymentId}/cancel")
	public ResponseEntity<PaymentCancelResponse> cancel(
		@AuthenticationPrincipal Long memberId,
		@PathVariable String portonePaymentId,
		@Valid @RequestBody PaymentCancelRequest request) {
		return ResponseEntity.ok(refundFacade.cancel(memberId, portonePaymentId, request));
	}
}