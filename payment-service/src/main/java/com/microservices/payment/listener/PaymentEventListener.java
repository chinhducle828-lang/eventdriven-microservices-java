package com.microservices.payment.listener;

import com.microservices.common.events.InventoryReservedEvent;
import com.microservices.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventListener {

    private final PaymentService paymentService;

    @KafkaListener(
            topics = "${app.kafka.topics.inventory-reserved}",
            groupId = "payment-service-group",
            containerFactory = "paymentKafkaListenerContainerFactory")
    public void handleInventoryReservedEvent(InventoryReservedEvent event) {
        log.info("Received InventoryReservedEvent: orderId={}, reserved={}",
                event.getOrderId(), event.getReserved());

        if (event.getReserved()) {
            paymentService.processPayment(event.getOrderId());
        } else {
            log.warn("Inventory reservation failed for order: {}. Reason: {}",
                    event.getOrderId(), event.getFailureReason());
        }
    }
}
</write_to_file>