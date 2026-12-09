package com.rsl.rabbitmq_assignment.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Main Topic Exchange
    public static final String ORDERS_EXCHANGE = "orders_exchange";

    // Dead Letter Exchange
    public static final String ORDERS_DLX = "orders_dlx";

    // Queue names
    public static final String INVENTORY_QUEUE = "inventory_queue";
    public static final String ANALYTICS_QUEUE = "analytics_queue";
    public static final String ORDERS_DLQ = "orders_dlq";

    // Routing keys
    public static final String INVENTORY_ROUTING_KEY = "order.created.*";
    public static final String ANALYTICS_ROUTING_KEY =
            "order.created.electronics";

    @Bean
    public TopicExchange ordersExchange() {
        return new TopicExchange(ORDERS_EXCHANGE);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(ORDERS_DLX);
    }

    @Bean
    public Queue inventoryQueue() {
        Map<String, Object> arguments = new HashMap<>();

        // Send rejected messages to the Dead Letter Exchange
        arguments.put("x-dead-letter-exchange", ORDERS_DLX);
        arguments.put("x-dead-letter-routing-key", ORDERS_DLQ);

        return new Queue(INVENTORY_QUEUE, true, false, false, arguments);
    }

    @Bean
    public Queue analyticsQueue() {
        return new Queue(ANALYTICS_QUEUE, true);
    }

    @Bean
    public Queue deadLetterQueue() {
        return new Queue(ORDERS_DLQ, true);
    }

    @Bean
    public Binding inventoryBinding() {
        return BindingBuilder
                .bind(inventoryQueue())
                .to(ordersExchange())
                .with(INVENTORY_ROUTING_KEY);
    }

    @Bean
    public Binding analyticsBinding() {
        return BindingBuilder
                .bind(analyticsQueue())
                .to(ordersExchange())
                .with(ANALYTICS_ROUTING_KEY);
    }

    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder
                .bind(deadLetterQueue())
                .to(deadLetterExchange())
                .with(ORDERS_DLQ);
    }
}