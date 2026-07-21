package com.microservices.order.event;

import com.microservices.common.events.OrderCancelledEvent;
import com.microservices.common.events.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.order-created}")
    private String orderCreatedTopic;

    @Value("${app.kafka.topics.order-cancelled}")
    private String orderCancelledTopic;

    public void publishOrderCreatedEvent(OrderCreatedEvent event) {
        event.setEventId(UUID.randomUUID().toString());
        log.info("Publishing OrderCreatedEvent: orderId={}", event.getOrderId());
        kafkaTemplate.send(orderCreatedTopic, event.getOrderId(), event);
    }

    public void publishOrderCancelledEvent(OrderCancelledEvent event) {
        event.setEventId(UUID.randomUUID().toString());
        log.info("Publishing OrderCancelledEvent: orderId={}", event.getOrderId());
        kafkaTemplate.send(orderCancelledTopic, event.getOrderId(), event);
    }
}
</write_to_file>