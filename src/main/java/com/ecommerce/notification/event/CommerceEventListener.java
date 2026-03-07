package com.ecommerce.notification.event;

import com.ecommerce.notification.Notification;
import com.ecommerce.notification.Notification.*;
import com.ecommerce.notification.NotificationService;
import com.ecommerce.notification.config.RabbitMQConfig;
import com.ecommerce.shared.event.payload.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class CommerceEventListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_USER_CREATED)
    public void onUserCreated(UserCreatedEvent event) {
        log.info("Sending welcome email to user: {}", event.userId());
        notificationService.send(Notification.builder()
                .userId(event.userId())
                .type(NotificationType.WELCOME)
                .channel(ChannelType.EMAIL)
                .recipient(event.email())
                .subject("Welcome to MyStore!")
                .templateId("welcome")
                .variables(Map.of("firstName", event.firstName()))
                .build());
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_ORDER_CREATED)
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("Sending order confirmation for: {}", event.orderNumber());
        notificationService.send(Notification.builder()
                .userId(event.userId())
                .type(NotificationType.ORDER_CONFIRMATION)
                .channel(ChannelType.EMAIL)
                .recipient(event.userId().toString()) // In production: look up user email
                .subject("Order Confirmed: " + event.orderNumber())
                .templateId("order-confirmation")
                .variables(Map.of(
                        "orderNumber", event.orderNumber(),
                        "totalAmount", event.totalAmount().toString(),
                        "itemCount", String.valueOf(event.items().size())))
                .build());
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_ORDER_SHIPPED)
    public void onOrderShipped(OrderShippedEvent event) {
        log.info("Sending shipping notification for: {}", event.orderNumber());
        notificationService.send(Notification.builder()
                .userId(event.userId())
                .type(NotificationType.SHIPPING_UPDATE)
                .channel(ChannelType.EMAIL)
                .recipient(event.userId().toString())
                .subject("Your order has shipped: " + event.orderNumber())
                .templateId("shipping-update")
                .variables(Map.of(
                        "orderNumber", event.orderNumber(),
                        "trackingNumber", event.trackingNumber() != null ? event.trackingNumber() : "",
                        "carrier", event.carrier() != null ? event.carrier() : ""))
                .build());
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_PAYMENT_COMPLETED)
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        log.info("Sending payment receipt for order: {}", event.orderId());
        notificationService.send(Notification.builder()
                .userId(event.userId())
                .type(NotificationType.PAYMENT_RECEIPT)
                .channel(ChannelType.EMAIL)
                .recipient(event.userId().toString())
                .subject("Payment Receipt")
                .templateId("payment-receipt")
                .variables(Map.of(
                        "amount", event.amount().toString(),
                        "currency", event.currency()))
                .build());
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_PAYMENT_FAILED)
    public void onPaymentFailed(PaymentFailedEvent event) {
        log.info("Sending payment failure notification for order: {}", event.orderId());
        notificationService.send(Notification.builder()
                .userId(event.userId())
                .type(NotificationType.PAYMENT_FAILURE)
                .channel(ChannelType.EMAIL)
                .recipient(event.userId().toString())
                .subject("Payment Failed")
                .templateId("payment-failure")
                .variables(Map.of("reason", event.reason()))
                .build());
    }
}
