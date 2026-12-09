package com.rsl.rabbitmq_assignment.producer;

import com.rsl.rabbitmq_assignment.config.RabbitMQConfig;
import com.rsl.rabbitmq_assignment.model.Order;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import tools.jackson.databind.ObjectMapper;

@Service
public class OrderPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public OrderPublisher(
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishOrder(Order order) throws Exception {

        // Create routing key based on order category
        String routingKey = "order.created." + order.getCategory();

        // Convert Order object into JSON
        String orderJson = objectMapper.writeValueAsString(order);

        // Create RabbitMQ message properties
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);

        // Attach unique order ID to message properties
        properties.setMessageId(order.getOrderId());
        properties.setHeader("order_id", order.getOrderId());

        // Create RabbitMQ message
        Message message = new Message(
                orderJson.getBytes(),
                properties
        );

        // Publish message to Topic Exchange
        rabbitTemplate.send(
                RabbitMQConfig.ORDERS_EXCHANGE,
                routingKey,
                message
        );

        System.out.println(
                "Published order: " + order.getOrderId()
                + " | Routing key: " + routingKey
        );
    }
}