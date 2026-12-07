package com.rsl.kafka.consumer;

public class CustomerNotificationConsumer {

    public static void main(String[] args) {

        OrderConsumer consumer = new OrderConsumer(
                "customer-notification-group",
                "Customer Notification Service"
        );

        consumer.start();
    }
}