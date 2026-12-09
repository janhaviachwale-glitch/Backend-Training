package com.rsl.rabbitmq_assignment.consumer;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.rabbitmq.client.Channel;
import com.rsl.rabbitmq_assignment.config.RabbitMQConfig;
import com.rsl.rabbitmq_assignment.model.Order;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import tools.jackson.databind.ObjectMapper;

@Service
public class AnalyticsConsumer {

    private final ObjectMapper objectMapper;

    private final Set<String> processedOrderIds =
            ConcurrentHashMap.newKeySet();

    public AnalyticsConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitMQConfig.ANALYTICS_QUEUE)
    public void receiveOrder(Message message, Channel channel)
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

            if (processedOrderIds.contains(orderId)) {
                System.out.println(
                        "Analytics Service: Duplicate order skipped: "
                        + orderId
                );

                channel.basicAck(deliveryTag, false);
                return;
            }

            System.out.println(
                    "Analytics Service: Recording high-value electronics sale for order "
                    + orderId
            );

            processedOrderIds.add(orderId);

            channel.basicAck(deliveryTag, false);

        } catch (Exception exception) {
            System.err.println(
                    "Analytics Service: Error processing message: "
                    + exception.getMessage()
            );

            channel.basicReject(deliveryTag, false);
        }
    }
}