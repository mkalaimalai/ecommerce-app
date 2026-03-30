package com.ecommerce.payment.repository;

import com.ecommerce.payment.domain.Payment;
import com.ecommerce.payment.domain.PaymentMethod;
import com.ecommerce.payment.domain.PaymentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class PaymentRepositoryIntegrationTest {

    @Autowired
    private PaymentRepository paymentRepository;

    @Test
    @DisplayName("should find payment by order ID")
    void shouldFindByOrderId() {
        UUID orderId = UUID.randomUUID();
        paymentRepository.save(createPayment(orderId));

        Optional<Payment> found = paymentRepository.findByOrderId(orderId);

        assertThat(found).isPresent();
        assertThat(found.get().getOrderId()).isEqualTo(orderId);
    }

    @Test
    @DisplayName("should find payments by user ID with pagination")
    void shouldFindByUserId() {
        UUID userId = UUID.randomUUID();
        paymentRepository.save(createPaymentForUser(userId));
        paymentRepository.save(createPaymentForUser(userId));

        Page<Payment> results = paymentRepository.findByUserId(userId, PageRequest.of(0, 10));

        assertThat(results.getTotalElements()).isEqualTo(2);
    }

    private Payment createPayment(UUID orderId) {
        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setUserId(UUID.randomUUID());
        payment.setAmount(new BigDecimal("99.99"));
        payment.setCurrency("USD");
        payment.setPaymentMethod(PaymentMethod.CREDIT_CARD);
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 8));
        return payment;
    }

    private Payment createPaymentForUser(UUID userId) {
        Payment payment = createPayment(UUID.randomUUID());
        payment.setUserId(userId);
        return payment;
    }
}
