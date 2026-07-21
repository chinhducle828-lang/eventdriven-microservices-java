package com.microservices.notification.listener;

import com.microservices.common.events.OrderCancelledEvent;
import com.microservices.common.events.OrderCreatedEvent;
import com.microservices.common.events.PaymentFailedEvent;
import com.microservices.common.events.PaymentProcessedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EventListeners {

    @KafkaListener(
            topics = "${app.kafka.topics.order-created}",
            groupId = "notification-service-group",
            containerFactory = "notificationKafkaListenerContainerFactory")
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("=== NOTIFICATION: Order Created ===");
        log.info("Sending email to customer: {}", event.getCustomerEmail());
        log.info("Order ID: {}, Amount: ${}", event.getOrderId(), event.getTotalAmount());
        log.info("Dear customer, your order {} has been created successfully.", event.getOrderId());
        log.info("====================================");
        // In production, use JavaMailSender to send actual emails
    }

    @KafkaListener(
            topics = "${app.kafka.topics.order-cancelled}",
            groupId = "notification-service-group",
            containerFactory = "notificationKafkaListenerContainerFactory")
    public void handleOrderCancelled(OrderCancelledEvent event) {
        log.info("=== NOTIFICATION: Order Cancelled ===");
        log.info("Order ID: {} has been cancelled.", event.getOrderId());
        log.info("Reason: {}", event.getReason());
        log.info("======================================");
        // In production, send cancellation email/SMS
    }

    @KafkaListener(
            topics = "${app.kafka.topics.payment-processed}",
            groupId = "notification-service-group",
            containerFactory = "notificationKafkaListenerContainerFactory")
    public void handlePaymentProcessed(PaymentProcessedEvent event) {
        log.info("=== NOTIFICATION: Payment Processed ===");
        log.info("Payment ID: {} for Order ID: {}", event.getPaymentId(), event.getOrderId());
        log.info("Amount: ${}, Status: {}", event.getAmount(), event.getStatus());
        log.info("Your payment of ${} has been processed successfully.", event.getAmount());
        log.info("========================================");
        // In production, send payment confirmation email
    }

    @KafkaListener(
            topics = "${app.kafka.topics.payment-failed}",
            groupId = "notification-service-group",
            containerFactory = "notificationKafkaListenerContainerFactory")
    public void handlePaymentFailed(PaymentFailedEvent event) {
        log.info("=== NOTIFICATION: Payment Failed ===");
        log.info("Order ID: {}", event.getOrderId());
        log.info("Amount: ${}, Reason: {}", event.getAmount(), event.getFailureReason());
        log.info("Payment failed. Please check your payment method and try again.");
        log.info("=====================================");
        // In production, send payment failure notification
    }
}
</write_to_file>