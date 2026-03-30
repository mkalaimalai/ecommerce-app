package com.ecommerce.payment.service;

import com.ecommerce.payment.domain.Payment;
import com.ecommerce.payment.domain.PaymentStatus;
import com.ecommerce.payment.dto.PaymentResponse;
import com.ecommerce.payment.dto.ProcessPaymentRequest;
import com.ecommerce.payment.dto.RefundRequest;
import com.ecommerce.payment.event.PaymentEventPublisher;
import com.ecommerce.payment.exception.PaymentNotFoundException;
import com.ecommerce.payment.exception.PaymentProcessingException;
import com.ecommerce.payment.repository.PaymentRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentEventPublisher paymentEventPublisher;
    private final MeterRegistry meterRegistry;

    private Counter paymentsProcessedCounter;
    private Counter paymentsFailedCounter;
    private DistributionSummary paymentAmountSummary;

    @PostConstruct
    void initMetrics() {
        paymentsProcessedCounter = Counter.builder("payments_processed_total")
                .description("Total number of payments processed")
                .tag("status", "COMPLETED")
                .register(meterRegistry);

        paymentsFailedCounter = Counter.builder("payments_failed_total")
                .description("Total number of failed payments")
                .register(meterRegistry);

        paymentAmountSummary = DistributionSummary.builder("payments_total_amount")
                .description("Distribution of payment amounts")
                .baseUnit("USD")
                .register(meterRegistry);
    }

    public PaymentResponse processPayment(ProcessPaymentRequest request) {
        Payment payment = new Payment();
        payment.setOrderId(request.orderId());
        payment.setUserId(request.userId());
        payment.setAmount(request.amount());
        payment.setCurrency(request.currency() != null ? request.currency() : "USD");
        payment.setPaymentMethod(request.paymentMethod());
        payment.setStatus(PaymentStatus.PROCESSING);

        // Simulate payment processing - always succeeds for now
        payment.setTransactionId("TXN-" + UUID.randomUUID());
        payment.setStatus(PaymentStatus.COMPLETED);

        Payment saved = paymentRepository.save(payment);
        paymentsProcessedCounter.increment();
        paymentAmountSummary.record(saved.getAmount().doubleValue());
        paymentEventPublisher.publishPaymentCompleted(saved);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(UUID id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with id: " + id));
        return toResponse(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByOrderId(UUID orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found for order: " + orderId));
        return toResponse(payment);
    }

    @Transactional(readOnly = true)
    public Page<PaymentResponse> getPaymentsByUser(UUID userId, Pageable pageable) {
        return paymentRepository.findByUserId(userId, pageable).map(this::toResponse);
    }

    public PaymentResponse refundPayment(UUID id, RefundRequest request) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with id: " + id));

        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new PaymentProcessingException(
                    "Cannot refund payment in status: " + payment.getStatus());
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setFailureReason(request.reason());
        Payment saved = paymentRepository.save(payment);
        paymentEventPublisher.publishPaymentRefunded(saved);
        return toResponse(saved);
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getTransactionId(),
                payment.getFailureReason(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}
