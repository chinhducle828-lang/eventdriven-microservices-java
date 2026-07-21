package com.microservices.inventory.event;

import com.microservices.common.events.InventoryReservedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.inventory-reserved}")
    private String inventoryReservedTopic;

    public void publishInventoryReservedEvent(InventoryReservedEvent event) {
        event.setEventId(UUID.randomUUID().toString());
        log.info("Publishing InventoryReservedEvent: orderId={}, reserved={}",
                event.getOrderId(), event.getReserved());
        kafkaTemplate.send(inventoryReservedTopic, event.getOrderId(), event);
    }
}
</write_to_file>