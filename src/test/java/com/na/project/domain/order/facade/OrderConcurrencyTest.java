package com.na.project.domain.order.facade;

import com.na.project.domain.cart.entity.CartItem;
import com.na.project.domain.cart.repository.CartItemRepository;
import com.na.project.domain.member.entity.Member;
import com.na.project.domain.member.repository.MemberRepository;
import com.na.project.domain.order.dto.OrderCheckoutRequest;
import com.na.project.domain.order.repository.OrderRepository;
import com.na.project.domain.payment.repository.PaymentRepository;
import com.na.project.domain.product.entity.Product;
import com.na.project.domain.product.entity.ProductStatus;
import com.na.project.domain.product.repository.ProductRepository;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
public class OrderConcurrencyTest {

	@Autowired
	private OrderFacade orderFacade;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private MemberRepository memberRepository;

	@Autowired
	private CartItemRepository cartItemRepository;

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private PaymentRepository paymentRepository;

	private Long productId;
	private Long buyer1Id;
	private Long buyer2Id;
	private Long buyer1CartItemId;
	private Long buyer2CartItemId;

	@BeforeEach
	void setUp() {
		// 1. 재고 1개짜리 테스트 상품 생성
		Product product = new Product();
		product.configureProduct(
			"동시성 테스트 상품",
			10000,
			1,
			"동시성 테스트용 상품 설명",
			ProductStatus.ON_SALE
		);
		product = productRepository.save(product);
		productId = product.getId();

		// 2. 구매자 2명 생성 및 장바구니 항목 저장
		Member buyer1 = memberRepository.save(
			new Member("구매자1", "buyer1@test.com", "encodedPw1!", "010-1111-1111")
		);
		Member buyer2 = memberRepository.save(
			new Member("구매자2", "buyer2@test.com", "encodedPw2!", "010-2222-2222")
		);
		buyer1Id = buyer1.getId();
		buyer2Id = buyer2.getId();

		CartItem cartItem1 = cartItemRepository.save(new CartItem(buyer1, product, 1));
		CartItem cartItem2 = cartItemRepository.save(new CartItem(buyer2, product, 1));
		buyer1CartItemId = cartItem1.getId();
		buyer2CartItemId = cartItem2.getId();
	}

	@AfterEach
	void tearDown() {
		// 외래키 참조 역순으로 정리
		paymentRepository.deleteAll();
		orderRepository.deleteAll();
		cartItemRepository.deleteAll();
		productRepository.deleteAll();
		memberRepository.deleteAll();
	}

	@Test
	@DisplayName("재고가 1개인 상품에 2명이 동시 주문하면 1명만 성공하고 1명은 재고 부족으로 실패한다")
	void createOrder_concurrentTwoBuyersForLastStock_onlyOneSucceeds() throws InterruptedException {
		// given
		int threadCount = 2;
		ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
		CountDownLatch readyLatch = new CountDownLatch(threadCount);
		CountDownLatch startLatch = new CountDownLatch(1);
		CountDownLatch doneLatch = new CountDownLatch(threadCount);

		AtomicInteger successCount = new AtomicInteger(0);
		AtomicInteger failCount = new AtomicInteger(0);
		List<Throwable> unexpectedExceptions = Collections.synchronizedList(new ArrayList<>());

		List<Long> buyerIds = List.of(buyer1Id, buyer2Id);
		List<Long> cartItemIds = List.of(buyer1CartItemId, buyer2CartItemId);

		// when
		for (int i = 0; i < threadCount; i++) {
			Long currentMemberId = buyerIds.get(i);
			List<Long> targetCartItemIds = List.of(cartItemIds.get(i));
			executorService.submit(() -> {
				readyLatch.countDown();
				try {
					startLatch.await();
					orderFacade.createOrder(currentMemberId, new OrderCheckoutRequest(targetCartItemIds));
					successCount.incrementAndGet();
				} catch (CustomException e) {
					if (e.getErrorCode() == ErrorCode.INSUFFICIENT_STOCK) {
						failCount.incrementAndGet();
					} else {
						unexpectedExceptions.add(e);
					}
				} catch (Throwable t) {
					unexpectedExceptions.add(t);
				} finally {
					doneLatch.countDown();
				}
			});
		}

		readyLatch.await();
		startLatch.countDown();
		boolean finished = doneLatch.await(10, TimeUnit.SECONDS);
		executorService.shutdownNow();
		assertThat(finished).isTrue();
		doneLatch.await(10, TimeUnit.SECONDS);
		executorService.shutdown();

		// then
		assertThat(unexpectedExceptions).isEmpty();
		assertThat(successCount.get()).isEqualTo(1);
		assertThat(failCount.get()).isEqualTo(1);

		Product updatedProduct = productRepository.findById(productId).orElseThrow();
		assertThat(updatedProduct.getStock()).isEqualTo(0);
		assertThat(updatedProduct.getStatus()).isEqualTo(ProductStatus.SOLD_OUT);
		assertThat(updatedProduct.getVersion()).isEqualTo(1L);
		System.out.println("최종 상품 상태 - stock=" + updatedProduct.getStock()
			+ ", status=" + updatedProduct.getStatus()
			+ ", version=" + updatedProduct.getVersion());
	}
}