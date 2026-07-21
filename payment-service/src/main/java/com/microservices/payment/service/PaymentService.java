package com.microservices.payment.service;

import com.microservices.common.events.PaymentFailedEvent;
import com.microservices.common.events.PaymentProcessedEvent;
import com.microservices.payment.event.PaymentEventPublisher;
import com.microservices.payment.model.Payment;
import com.microservices.payment.repository.PaymentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentEventPublisher eventPublisher;

    @Transactional
    public void processPayment(String orderId) {
        log.info("Processing payment for order: {}", orderId);

        try {
            // Simulate payment processing logic
            boolean paymentSuccess = simulatePaymentProcessing();

            if (paymentSuccess) {
                Payment payment = Payment.builder()
                        .orderId(orderId)
                        .amount(new BigDecimal("100.00"))
                        .status("COMPLETED")
                        .processedAt(LocalDateTime.now())
                        .build();

                Payment savedPayment = paymentRepository.save(payment);

                PaymentProcessedEvent event = PaymentProcessedEvent.builder()
                        .orderId(orderId)
                        .paymentId(savedPayment.getId())
                        .amount(savedPayment.getAmount())
                        .status(savedPayment.getStatus())
                        .processedAt(savedPayment.getProcessedAt())
                        .build();

                eventPublisher.publishPaymentProcessed(event);
                log.info("Payment processed successfully for order: {}", orderId);
            } else {
                throw new RuntimeException("Payment processing failed");
            }
        } catch (Exception e) {
            log.error("Payment failed for order: {}", orderId, e);

            PaymentFailedEvent failedEvent = PaymentFailedEvent.builder()
                    .orderId(orderId)
                    .amount(new BigDecimal("100.00"))
                    .failureReason(e.getMessage())
                    .failedAt(LocalDateTime.now())
                    .build();

            eventPublisher.publishPaymentFailed(failedEvent);
        }
    }

    @Transactional
    public void processPayment(String orderId, BigDecimal amount) {
        log.info("Processing payment of {} for order: {}", amount, orderId);

        Payment payment = Payment.builder()
                .orderId(orderId)
                .amount(amount)
                .status("COMPLETED")
                .processedAt(LocalDateTime.now())
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        PaymentProcessedEvent event = PaymentProcessedEvent.builder()
                .orderId(orderId)
                .paymentId(savedPayment.getId())
                .amount(savedPayment.getAmount())
                .status(savedPayment.getStatus())
                .processedAt(savedPayment.getProcessedAt())
                .build();

        eventPublisher.publishPaymentProcessed(event);
        log.info("Payment of {} processed for order: {}", amount, orderId);
    }

    private boolean simulatePaymentProcessing() {
        // Simulate payment gateway call - 90% success rate
        return Math.random() > 0.1;
    }
}
</write_to_file>