package com.ssk.order.event;

import com.ssk.order.client.NotificationClient;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Async domain-event handlers on the in-JVM {@code LocalEventBus}.
 * Notification dispatch is decoupled from the order request path — the API
 * returns once the order is confirmed; the customer email goes out on the
 * bus worker thread. Cross-service fan-out (shipment tracking updates etc.)
 * belongs on Kafka when introduced.
 */
@Component
public class OrderEventSubscriber {

    private static final Logger log = LoggerFactory.getLogger(OrderEventSubscriber.class);

    private final com.ssk.event.LocalEventBus eventBus;
    private final NotificationClient notificationClient;

    public OrderEventSubscriber(com.ssk.event.LocalEventBus eventBus,
                                NotificationClient notificationClient) {
        this.eventBus = eventBus;
        this.notificationClient = notificationClient;
    }

    @PostConstruct
    void subscribe() {
        eventBus.subscribe("order.placed", OrderPlacedEvent.class, this::onOrderPlaced);
        eventBus.subscribe("return.decided", ReturnDecidedEvent.class, this::onReturnDecided);
    }

    private void onOrderPlaced(OrderPlacedEvent event) {
        if (event.customerEmail() == null || event.customerEmail().isBlank()) {
            return;
        }
        try {
            notificationClient.sendNotification(new NotificationClient.NotificationPayload(
                    event.customerEmail(),
                    "Order " + event.orderNumber() + " confirmed. Total: " + event.totalPrice(),
                    "EMAIL"
            ));
        } catch (Exception ex) {
            log.warn("Async notification failed for order {}: {}", event.orderNumber(), ex.getMessage());
        }
    }

    private void onReturnDecided(ReturnDecidedEvent event) {
        log.info("Return {} for order {} decided: {} by {}",
                event.status(), event.orderNumber(), event.decidedBy(), event.tenantId());
    }
}
