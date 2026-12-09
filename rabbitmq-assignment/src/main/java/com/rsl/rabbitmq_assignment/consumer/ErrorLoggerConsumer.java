package com.rsl.rabbitmq_assignment.consumer;

import java.io.IOException;

import com.rabbitmq.client.Channel;
import com.rsl.rabbitmq_assignment.config.RabbitMQConfig;
import com.rsl.rabbitmq_assignment.model.Order;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import tools.jackson.databind.ObjectMapper;

@Service
public class ErrorLoggerConsumer {

    private final ObjectMapper objectMapper;

    public ErrorLoggerConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitMQConfig.ORDERS_DLQ)
    public void receiveRejectedOrder(Message message, Channel channel)
            throws IOException {

        long deliveryTag =
                message.getMessageProperties().getDeliveryTag();

        try {
            Order order = objectMapper.readValue(
                    message.getBody(),
                    Order.class
            );

            String orderId =
                    message.getMessageProperties().getMessageId();

            if (orderId == null || orderId.isBlank()) {
                orderId = order.getOrderId();
            }

            System.out.println(
                    "Error Logger: Invalid order "
                    + orderId
                    + " routed to DLX"
            );

            channel.basicAck(deliveryTag, false);

        } catch (Exception exception) {
            System.err.println(
                    "Error Logger: Unable to process dead-letter message: "
                    + exception.getMessage()
            );

            channel.basicReject(deliveryTag, false);
        }
    }
}