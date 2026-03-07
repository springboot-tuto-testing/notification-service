package com.ecommerce.notification.event;

import com.ecommerce.notification.Notification;
import com.ecommerce.notification.Notification.*;
import com.ecommerce.notification.NotificationService;
import com.ecommerce.notification.config.RabbitMQConfig;
import com.ecommerce.shared.event.payload.LowStockEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class CatalogEventListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_LOW_STOCK)
    public void onLowStock(LowStockEvent event) {
        log.warn("Low stock alert: product={}, qty={}, threshold={}",
                event.productName(), event.currentStock(), event.threshold());
        notificationService.send(Notification.builder()
                .type(NotificationType.LOW_STOCK_ALERT)
                .channel(ChannelType.EMAIL)
                .recipient("admin@ecommerce.com")
                .subject("⚠️ Low Stock Alert: " + event.productName())
                .templateId("low-stock-alert")
                .variables(Map.of(
                        "productName", event.productName(),
                        "currentStock", String.valueOf(event.currentStock()),
                        "threshold", String.valueOf(event.threshold())))
                .build());
    }
}
