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
public class InventoryConsumer {

    private final ObjectMapper objectMapper;

    // Stores IDs of orders that have already been processed.
    private final Set<String> processedOrderIds =
            ConcurrentHashMap.newKeySet();

    public InventoryConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitMQConfig.INVENTORY_QUEUE)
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

            // Check for duplicate orders.
            if (processedOrderIds.contains(orderId)) {
                System.out.println(
                        "Inventory Service: Duplicate order skipped: "
                        + orderId
                );

                channel.basicAck(deliveryTag, false);
                return;
            }

            // Reject invalid quantities without requeueing.
            if (order.getQuantity() <= 0) {
                System.out.println(
                        "Inventory Service: Rejecting invalid order: "
                        + orderId
                );

                channel.basicReject(deliveryTag, false);
                return;
            }

            // Simulate inventory stock reservation.
            System.out.println(
                    "Inventory Service: Reserved stock for order "
                    + orderId
                    + " | Category: " + order.getCategory()
                    + " | Quantity: " + order.getQuantity()
            );

            processedOrderIds.add(orderId);

            // Confirm successful processing to RabbitMQ.
            channel.basicAck(deliveryTag, false);

        } catch (Exception exception) {
            System.err.println(
                    "Inventory Service: Error processing message: "
                    + exception.getMessage()
            );

            // Do not requeue failed messages.
            channel.basicReject(deliveryTag, false);
        }
    }
}