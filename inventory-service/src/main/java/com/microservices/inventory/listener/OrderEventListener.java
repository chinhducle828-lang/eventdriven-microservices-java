package com.microservices.inventory.listener;

import com.microservices.common.events.OrderCancelledEvent;
import com.microservices.common.events.OrderCreatedEvent;
import com.microservices.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final InventoryService inventoryService;

    @KafkaListener(
            topics = "${app.kafka.topics.order-created}",
            groupId = "inventory-service-group",
            containerFactory = "kafkaListenerContainerFactory")
    public void handleOrderCreatedEvent(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent: orderId={}", event.getOrderId());
        inventoryService.reserveInventory(event);
    }

    @KafkaListener(
            topics = "${app.kafka.topics.order-cancelled}",
            groupId = "inventory-service-group",
            containerFactory = "kafkaListenerContainerFactory")
    public void handleOrderCancelledEvent(OrderCancelledEvent event) {
        log.info("Received OrderCancelledEvent: orderId={}", event.getOrderId());
        inventoryService.releaseInventory(event);
    }
}
</write_to_file>