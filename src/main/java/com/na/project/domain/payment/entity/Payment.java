package com.na.project.domain.payment.entity;

import java.time.LocalDateTime;
import java.util.UUID;

// import com.na.project.domain.order.entity.Order; // TODO(재원): 실제 Order 경로로 수정
import com.na.project.global.entity.BaseEntity;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
// import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
// import jakarta.persistence.JoinColumn;
// import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "payments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 주문 1건당 결제 1건 (재결제 시 새 주문 생성 정책). @OneToOne 대신 @ManyToOne + unique
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "order_id", nullable = false, unique = true)
//    private Order order;


    // 주문 1건당 결제 1건 (재결제 시 새 주문 생성 정책)
    // TODO: Order 엔티티 머지 후 @ManyToOne(LAZY) + unique 연관관계로 변경 검토
    @Column(name = "order_id", nullable = false, unique = true)
    private Long orderId;

    // 서버가 "pay_" + UUID(36자) = 40자로 발급. 여유를 두어 70
    @Column(name = "portone_payment_id", nullable = false, unique = true, length = 70)
    private String portonePaymentId;

    // 주문 금액 합계. 결제 확정 시 PortOne 실제 결제 금액과 비교하는 기준값
    @Column(name = "total_amount", nullable = false)
    private int totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

//    private Payment(Order order, int totalAmount) {
//        this.order = order;
//        this.totalAmount = totalAmount;
//        this.portonePaymentId = "pay_" + UUID.randomUUID();
//        this.status = PaymentStatus.IN_PROGRESS;
//    }

//    // 체크아웃(주문 생성) 시 호출
//    public static Payment create(Order order, int totalAmount) {
//        if (totalAmount < 0) {
//            throw new CustomException(ErrorCode.AMOUNT_MISMATCH);
//        }
//        return new Payment(order, totalAmount);
//    }

    private Payment(Long orderId, int totalAmount) {
        this.orderId = orderId;
        this.totalAmount = totalAmount;
        this.portonePaymentId = "pay_" + UUID.randomUUID();
        this.status = PaymentStatus.IN_PROGRESS;
        // 나머지(portonePaymentId, totalAmount, status)는 그대로
    }

    public static Payment create(Long orderId, int totalAmount) {
        return new Payment(orderId, totalAmount);
    }

    // 환불(성제 님)에서 사용: PAID → REFUNDED
    public void markAsRefunded() {
        if (!status.canTransitTo(PaymentStatus.REFUNDED)) {
            throw new CustomException(ErrorCode.INVALID_PAYMENT_STATUS);
        }
        this.status = PaymentStatus.REFUNDED;
    }
}
