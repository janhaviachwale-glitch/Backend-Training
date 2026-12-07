package com.rsl.kafka.producer;

import com.rsl.kafka.model.OrderEvent;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class OrderProducerApp {

    public static void main(String[] args) {

        if (args.length < 3) {
            System.out.println(
                    "Usage: <restaurantId> <customerName> <item1,item2,...>"
            );
            return;
        }

        String restaurantId = args[0];
        String customerName = args[1];

        List<String> items = Arrays.asList(args[2].split(","));

        String orderId = UUID.randomUUID().toString();

        OrderEvent order = new OrderEvent(
                orderId,
                restaurantId,
                customerName,
                items,
                Instant.now(),
                "PLACED"
        );

        OrderProducer producer = new OrderProducer();

        try {
            producer.publishOrder(order);
        } finally {
            producer.close();
        }
    }
}