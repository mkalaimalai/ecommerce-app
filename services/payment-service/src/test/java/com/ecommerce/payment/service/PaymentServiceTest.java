package com.ecommerce.payment.service;

import com.ecommerce.payment.domain.Payment;
import com.ecommerce.payment.domain.PaymentMethod;
import com.ecommerce.payment.domain.PaymentStatus;
import com.ecommerce.payment.dto.PaymentResponse;
import com.ecommerce.payment.dto.ProcessPaymentRequest;
import com.ecommerce.payment.dto.RefundRequest;
import com.ecommerce.payment.event.PaymentEventPublisher;
import com.ecommerce.payment.exception.PaymentNotFoundException;
import com.ecommerce.payment.exception.PaymentProcessingException;
import com.ecommerce.payment.repository.PaymentRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock private PaymentRepository paymentRepository;
    @Mock private PaymentEventPublisher paymentEventPublisher;
    @Spy private MeterRegistry meterRegistry = new SimpleMeterRegistry();

    @InjectMocks
    private PaymentService paymentService;

    private UUID paymentId;
    private UUID orderId;
    private UUID userId;
    private Payment samplePayment;

    @BeforeEach
    void setUp() {
        paymentService.initMetrics();
        paymentId = UUID.randomUUID();
        orderId = UUID.randomUUID();
        userId = UUID.randomUUID();
        samplePayment = createSamplePayment();
    }

    @Nested
    @DisplayName("processPayment")
    class ProcessPayment {
        @Test
        @DisplayName("should process payment and set COMPLETED status")
        void shouldProcessPayment() {
            var request = new ProcessPaymentRequest(orderId, userId, new BigDecimal("99.99"), "USD", PaymentMethod.CREDIT_CARD);
            when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
                Payment p = inv.getArgument(0);
                p.setId(paymentId);
                p.setCreatedAt(LocalDateTime.now());
                p.setUpdatedAt(LocalDateTime.now());
                return p;
            });

            PaymentResponse response = paymentService.processPayment(request);

            assertThat(response.status()).isEqualTo(PaymentStatus.COMPLETED);
            assertThat(response.transactionId()).startsWith("TXN-");
            verify(paymentEventPublisher).publishPaymentCompleted(any(Payment.class));
        }

        @Test
        @DisplayName("should default currency to USD when not provided")
        void shouldDefaultCurrencyToUsd() {
            var request = new ProcessPaymentRequest(orderId, userId, BigDecimal.TEN, null, PaymentMethod.CREDIT_CARD);
            when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
                Payment p = inv.getArgument(0);
                p.setId(paymentId);
                p.setCreatedAt(LocalDateTime.now());
                p.setUpdatedAt(LocalDateTime.now());
                return p;
            });

            PaymentResponse response = paymentService.processPayment(request);

            assertThat(response.currency()).isEqualTo("USD");
        }
    }

    @Nested
    @DisplayName("refundPayment")
    class RefundPayment {
        @Test
        @DisplayName("should refund completed payment")
        void shouldRefundCompletedPayment() {
            samplePayment.setStatus(PaymentStatus.COMPLETED);
            when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(samplePayment));
            when(paymentRepository.save(any(Payment.class))).thenReturn(samplePayment);

            PaymentResponse response = paymentService.refundPayment(paymentId, new RefundRequest(paymentId, "Customer requested"));

            assertThat(response.status()).isEqualTo(PaymentStatus.REFUNDED);
            verify(paymentEventPublisher).publishPaymentRefunded(any(Payment.class));
        }

        @Test
        @DisplayName("should throw when refunding non-completed payment")
        void shouldThrowWhenRefundingNonCompletedPayment() {
            samplePayment.setStatus(PaymentStatus.PROCESSING);
            when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(samplePayment));

            assertThatThrownBy(() -> paymentService.refundPayment(paymentId, new RefundRequest(paymentId, "reason")))
                    .isInstanceOf(PaymentProcessingException.class)
                    .hasMessageContaining("PROCESSING");
        }
    }

    @Nested
    @DisplayName("getPaymentById")
    class GetPaymentById {
        @Test
        @DisplayName("should return payment when found")
        void shouldReturnPayment() {
            when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(samplePayment));

            PaymentResponse response = paymentService.getPaymentById(paymentId);

            assertThat(response.id()).isEqualTo(paymentId);
        }

        @Test
        @DisplayName("should throw when not found")
        void shouldThrowWhenNotFound() {
            when(paymentRepository.findById(paymentId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> paymentService.getPaymentById(paymentId))
                    .isInstanceOf(PaymentNotFoundException.class);
        }
    }

    private Payment createSamplePayment() {
        Payment payment = new Payment();
        payment.setId(paymentId);
        payment.setOrderId(orderId);
        payment.setUserId(userId);
        payment.setAmount(new BigDecimal("99.99"));
        payment.setCurrency("USD");
        payment.setPaymentMethod(PaymentMethod.CREDIT_CARD);
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setTransactionId("TXN-123");
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());
        return payment;
    }
}
