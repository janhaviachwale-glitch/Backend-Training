package com.rsl.kafka.consumer;

public class KitchenConsumer {

    public static void main(String[] args) {

        OrderConsumer consumer = new OrderConsumer(
                "kitchen-service-group",
                "Kitchen Service"
        );

        consumer.start();
    }
}