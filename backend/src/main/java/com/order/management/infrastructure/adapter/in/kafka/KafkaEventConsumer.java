package com.order.management.infrastructure.adapter.in.kafka;

import com.order.management.infrastructure.adapter.out.messaging.event.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

/**
 * Kafka consumer that listens to order events
 * Demonstrates event-driven architecture by consuming published events
 *
 * In a real system, this could:
 * - Send email notifications
 * - Send SMS notifications
 * - Trigger push notifications
 * - Integrate with external notification services
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaEventConsumer {

    /**
     * Consumes order events from Kafka topic
     *
     * @param event The order event
     * @param partition The partition number
     * @param offset The message offset
     */
    @KafkaListener(
            topics = "${kafka.topic.order-events:order-events}",
            groupId = "${kafka.consumer.group-id:order-management-group}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeOrderEvent(
            @Payload OrderEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        try {
            log.info("  Received event from Kafka - Partition: {}, Offset: {}", partition, offset);

            switch (event.getEventType()) {
                case "ORDER_CREATED":
                    handleOrderCreated(event);
                    break;
                case "ORDER_UPDATED":
                    handleOrderStatusUpdated(event);
                    break;
                case "ORDER_CANCELLED":
                    handleOrderCancelled(event);
                    break;
                default:
                    log.warn("Unknown event type: {}", event.getEventType());
            }

        } catch (Exception e) {
            log.error("Error processing Kafka message: {}", e.getMessage(), e);
        }
    }

    /**
     * Handles ORDER_CREATED events
     * Sends confirmation notification to customer
     */
    private void handleOrderCreated(OrderEvent event) {
        log.info("  ORDER_CREATED Event Processed:");
        log.info("   Order ID: {}", event.getOrderId());
        log.info("   Customer: {} ({})", event.getCustomerName(), event.getCustomerEmail());
        log.info("   Total: ${}", String.format("%.2f", event.getTotalAmount()));
        log.info("   Status: {}", event.getStatus());

        notifyCustomer(event.getCustomerEmail(), "Order Confirmation",
            String.format("Your order %s has been successfully created! Total amount: $%.2f",
                event.getOrderId(), event.getTotalAmount()));
    }

    /**
     * Handles ORDER_UPDATED events
     * Sends status update notification to customer
     */
    private void handleOrderStatusUpdated(OrderEvent event) {
        log.info("  ORDER_UPDATED Event Processed:");
        log.info("   Order ID: {}", event.getOrderId());
        log.info("   New Status: {}", event.getStatus());

        String message = getStatusUpdateMessage(event);
        notifyCustomer(event.getCustomerEmail(), "Order Status Update", message);

        switch (event.getStatus().toString()) {
            case "CONFIRMED":
                log.info("   Order confirmed - Customer notified");
                break;
            case "SHIPPED":
                log.info("   Order shipped - Tracking notification sent");
                break;
            case "DELIVERED":
                log.info("   Order delivered - Thank you notification sent");
                break;
        }
    }

    /**
     * Handles ORDER_CANCELLED events
     * Sends cancellation notification to customer
     */
    private void handleOrderCancelled(OrderEvent event) {
        log.info("  ORDER_CANCELLED Event Processed:");
        log.info("   Order ID: {}", event.getOrderId());
        log.info("   Customer: {}", event.getCustomerEmail());

        notifyCustomer(event.getCustomerEmail(), "Order Cancelled",
            String.format("Your order %s has been cancelled. If you have any questions, please contact support.",
                event.getOrderId()));

        log.info("   [SIMULATED] Processing refund if applicable");
    }

    /**
     * Simulates customer notification
     * In production: integrate with email service (SendGrid, AWS SES, etc.)
     */
    private void notifyCustomer(String email, String subject, String message) {
        log.info("    [SIMULATED] Sending notification to customer:");
        log.info("      To: {}", email);
        log.info("      Subject: {}", subject);
        log.info("      Message: {}", message);
    }

    /**
     * Generates status update message for customer
     */
    private String getStatusUpdateMessage(OrderEvent event) {
        switch (event.getStatus().toString()) {
            case "CONFIRMED":
                return String.format("Good news! Your order %s has been confirmed and is being processed.",
                    event.getOrderId());
            case "SHIPPED":
                return String.format("Your order %s has been shipped and is on its way!",
                    event.getOrderId());
            case "DELIVERED":
                return String.format("Your order %s has been delivered. Thank you for your purchase!",
                    event.getOrderId());
            case "CANCELLED":
                return String.format("Your order %s has been cancelled.",
                    event.getOrderId());
            default:
                return String.format("Your order %s status has been updated to: %s",
                    event.getOrderId(), event.getStatus());
        }
    }
}
