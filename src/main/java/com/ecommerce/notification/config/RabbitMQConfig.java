package com.ecommerce.notification.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "ecommerce.events";

    // Queues consumed by notification-service
    public static final String QUEUE_USER_CREATED       = "notification.user.created";
    public static final String QUEUE_ORDER_CREATED       = "notification.order.created";
    public static final String QUEUE_ORDER_SHIPPED       = "notification.order.shipped";
    public static final String QUEUE_PAYMENT_COMPLETED   = "notification.payment.completed";
    public static final String QUEUE_PAYMENT_FAILED      = "notification.payment.failed";
    public static final String QUEUE_LOW_STOCK           = "notification.inventory.low_stock";

    @Bean
    public TopicExchange ecommerceExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, Jackson2JsonMessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }

    // ── Queue declarations ───────────────────────────────────
    @Bean public Queue userCreatedQueue()      { return new Queue(QUEUE_USER_CREATED, true); }
    @Bean public Queue orderCreatedQueue()     { return new Queue(QUEUE_ORDER_CREATED, true); }
    @Bean public Queue orderShippedQueue()     { return new Queue(QUEUE_ORDER_SHIPPED, true); }
    @Bean public Queue paymentCompletedQueue() { return new Queue(QUEUE_PAYMENT_COMPLETED, true); }
    @Bean public Queue paymentFailedQueue()    { return new Queue(QUEUE_PAYMENT_FAILED, true); }
    @Bean public Queue lowStockQueue()         { return new Queue(QUEUE_LOW_STOCK, true); }

    // ── Bindings ─────────────────────────────────────────────
    @Bean public Binding bindUserCreated(Queue userCreatedQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(userCreatedQueue).to(ecommerceExchange).with("commerce.user.created");
    }
    @Bean public Binding bindOrderCreated(Queue orderCreatedQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(orderCreatedQueue).to(ecommerceExchange).with("commerce.order.created");
    }
    @Bean public Binding bindOrderShipped(Queue orderShippedQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(orderShippedQueue).to(ecommerceExchange).with("commerce.order.shipped");
    }
    @Bean public Binding bindPaymentCompleted(Queue paymentCompletedQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(paymentCompletedQueue).to(ecommerceExchange).with("commerce.payment.completed");
    }
    @Bean public Binding bindPaymentFailed(Queue paymentFailedQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(paymentFailedQueue).to(ecommerceExchange).with("commerce.payment.failed");
    }
    @Bean public Binding bindLowStock(Queue lowStockQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(lowStockQueue).to(ecommerceExchange).with("catalog.inventory.low_stock");
    }
}
