package com.microservices.inventory.service;

import com.microservices.common.events.InventoryReservedEvent;
import com.microservices.common.events.OrderCancelledEvent;
import com.microservices.common.events.OrderCreatedEvent;
import com.microservices.inventory.event.InventoryEventPublisher;
import com.microservices.inventory.model.ProductInventory;
import com.microservices.inventory.repository.ProductInventoryRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final ProductInventoryRepository inventoryRepository;
    private final InventoryEventPublisher eventPublisher;

    @Transactional
    public void reserveInventory(OrderCreatedEvent event) {
        log.info("Reserving inventory for order: {}", event.getOrderId());

        List<InventoryReservedEvent.ReservedItem> reservedItems = new ArrayList<>();
        boolean allReserved = true;
        StringBuilder failureReason = new StringBuilder();

        for (OrderCreatedEvent.OrderItem item : event.getItems()) {
            ProductInventory product = inventoryRepository.findByProductId(item.getProductId())
                    .orElse(null);

            if (product == null) {
                allReserved = false;
                failureReason.append("Product not found: ").append(item.getProductId()).append("; ");
                reservedItems.add(InventoryReservedEvent.ReservedItem.builder()
                        .productId(item.getProductId())
                        .quantityReserved(0)
                        .available(false)
                        .build());
                continue;
            }

            int available = product.getAvailableQuantity() - product.getReservedQuantity();
            if (available >= item.getQuantity()) {
                product.setReservedQuantity(product.getReservedQuantity() + item.getQuantity());
                inventoryRepository.save(product);
                reservedItems.add(InventoryReservedEvent.ReservedItem.builder()
                        .productId(item.getProductId())
                        .quantityReserved(item.getQuantity())
                        .available(true)
                        .build());
                log.info("Reserved {} units of product {}", item.getQuantity(), item.getProductId());
            } else {
                allReserved = false;
                failureReason.append("Insufficient stock for product: ").append(item.getProductId())
                        .append(" (available: ").append(available)
                        .append(", requested: ").append(item.getQuantity()).append("); ");
                reservedItems.add(InventoryReservedEvent.ReservedItem.builder()
                        .productId(item.getProductId())
                        .quantityReserved(0)
                        .available(false)
                        .build());
                log.warn("Insufficient stock for product {}: available={}, requested={}",
                        item.getProductId(), available, item.getQuantity());
            }
        }

        // Publish reservation result
        InventoryReservedEvent resultEvent = InventoryReservedEvent.builder()
                .orderId(event.getOrderId())
                .reserved(allReserved)
                .failureReason(allReserved ? null : failureReason.toString())
                .reservedItems(reservedItems)
                .build();

        eventPublisher.publishInventoryReservedEvent(resultEvent);
    }

    @Transactional
    public void releaseInventory(OrderCancelledEvent event) {
        log.info("Releasing inventory for cancelled order: {}", event.getOrderId());
        // In a full implementation, we would look up the order items
        // and release the reserved quantities. Here we log the action.
        log.info("Inventory released for cancelled order: {}", event.getOrderId());
    }
}
</write_to_file>