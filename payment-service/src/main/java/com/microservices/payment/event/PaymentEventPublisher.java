package com.microservices.payment.event;

import com.microservices.common.events.PaymentFailedEvent;
import com.microservices.common.events.PaymentProcessedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventPublisher {

    private final KafkaTemplate<String, Object> paymentKafkaTemplate;

    @Value("${app.kafka.topics.payment-processed}")
    private String paymentProcessedTopic;

    @Value("${app.kafka.topics.payment-failed}")
    private String paymentFailedTopic;

    public void publishPaymentProcessed(PaymentProcessedEvent event) {
        event.setEventId(UUID.randomUUID().toString());
        log.info("Publishing PaymentProcessedEvent: orderId={}, paymentId={}",
                event.getOrderId(), event.getPaymentId());
        paymentKafkaTemplate.send(paymentProcessedTopic, event.getOrderId(), event);
    }

    public void publishPaymentFailed(PaymentFailedEvent event) {
        event.setEventId(UUID.randomUUID().toString());
        log.info("Publishing PaymentFailedEvent: orderId={}, reason={}",
                event.getOrderId(), event.getFailureReason());
        paymentKafkaTemplate.send(paymentFailedTopic, event.getOrderId(), event);
    }
}
</write_to_file>