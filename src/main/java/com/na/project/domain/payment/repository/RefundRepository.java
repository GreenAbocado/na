package com.na.project.domain.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.na.project.domain.payment.entity.Refund;

public interface RefundRepository extends JpaRepository<Refund, Long> {
}