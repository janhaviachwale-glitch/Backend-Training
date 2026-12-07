package com.rsl.kafka.consumer;

public class InventoryConsumer {

    public static void main(String[] args) {

        OrderConsumer consumer = new OrderConsumer(
                "inventory-service-group",
                "Inventory Service"
        );

        consumer.start();
    }
}