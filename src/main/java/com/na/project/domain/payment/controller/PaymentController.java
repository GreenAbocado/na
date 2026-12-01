package com.na.project.domain.payment.controller;

import com.na.project.domain.payment.dto.PaymentResponse;
import com.na.project.domain.payment.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.na.project.domain.payment.dto.PaymentConfirmRequest;
import com.na.project.domain.payment.dto.PaymentConfirmResponse;
import com.na.project.domain.payment.service.PaymentFacade;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentFacade paymentFacade;
    private final PaymentService paymentService;

    @PostMapping("/confirm")
    public ResponseEntity<PaymentConfirmResponse> confirm(
            @AuthenticationPrincipal Long memberId,
            @Valid @RequestBody PaymentConfirmRequest request) {
        return ResponseEntity.ok(paymentFacade.confirm(memberId, request));
    }

    @GetMapping("/{portonePaymentId}")
    public ResponseEntity<PaymentResponse> getPayment(
            @AuthenticationPrincipal Long memberId,
            @PathVariable String portonePaymentId) {
        return ResponseEntity.ok(paymentService.getMyPayment(memberId, portonePaymentId));
    }
}
