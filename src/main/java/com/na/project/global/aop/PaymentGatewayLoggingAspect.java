package com.na.project.global.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Aspect
@Component
public class PaymentGatewayLoggingAspect {

	// 적용 대상: PG 호출(PaymentGateway 구현체)만. DB·주문 처리 시간이 섞이지 않는다
	@Pointcut("execution(* com.na.project.domain.payment.port.PaymentGateway.*(..))")
	private void paymentGateway() {
	}

	@Around("paymentGateway()")
	public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
		String method = joinPoint.getSignature().toShortString();
		String paymentId = extractPaymentId(joinPoint.getArgs());
		long start = System.currentTimeMillis();

		try {
			Object result = joinPoint.proceed();   // 진짜 PG 호출
			log.info("[PG] {} paymentId={} 완료 ({}ms)", method, paymentId, elapsed(start));
			return result;
		} catch (Throwable t) {
			log.warn("[PG] {} paymentId={} 실패 ({}ms): {}",
				method, paymentId, elapsed(start), t.getClass().getSimpleName());
			throw t;   // 예외를 삼키지 않고 그대로 던진다 (Facade의 catch가 처리)
		}
	}

	// 조회·취소 모두 첫 번째 인자가 결제 ID
	private String extractPaymentId(Object[] args) {
		return args.length > 0 ? String.valueOf(args[0]) : "-";
	}

	private long elapsed(long start) {
		return System.currentTimeMillis() - start;
	}
}