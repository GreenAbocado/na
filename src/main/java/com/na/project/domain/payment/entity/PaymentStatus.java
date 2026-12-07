package com.na.project.domain.payment.entity;

/**
 * 결제 상태 머신
 * - IN_PROGRESS → PAID     : 결제 성공
 * - IN_PROGRESS → FAILED   : 결제 미완료 (PG 실패, 금액 불일치 등)
 * - PAID        → REFUNDED : 성공한 결제의 사후 취소 (환불)
 */
public enum PaymentStatus {
    IN_PROGRESS {
        @Override
        public boolean canTransitTo(PaymentStatus target) {
            return target == PAID || target == FAILED;
        }
    },
    PAID {
        @Override
        public boolean canTransitTo(PaymentStatus target) {
            return target == REFUNDED;
        }
    },
    FAILED {
        @Override
        public boolean canTransitTo(PaymentStatus target) {
            return false;
        }
    },
    REFUNDED {
        @Override
        public boolean canTransitTo(PaymentStatus target) {
            return false;
        }
    };

    public abstract boolean canTransitTo(PaymentStatus target);
}