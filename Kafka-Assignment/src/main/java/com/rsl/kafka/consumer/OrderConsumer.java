package com.rsl.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.rsl.kafka.config.KafkaConsumerConfig;
import com.rsl.kafka.model.OrderEvent;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;
import java.util.Properties;

public class OrderConsumer {

    private static final String TOPIC = "restaurant.orders.created";

    private final KafkaConsumer<String, String> consumer;
    private final ObjectMapper objectMapper;
    private final String serviceName;

    public OrderConsumer(String groupId, String serviceName) {

        Properties properties =
                KafkaConsumerConfig.getConsumerProperties(groupId);

        this.consumer = new KafkaConsumer<>(properties);
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.serviceName = serviceName;
    }

    public void start() {

        consumer.subscribe(Collections.singletonList(TOPIC));

        System.out.println(serviceName + " started...");
        System.out.println("Subscribed to topic: " + TOPIC);

        try {
            while (true) {

                ConsumerRecords<String, String> records =
                        consumer.poll(Duration.ofMillis(1000));

                for (ConsumerRecord<String, String> record : records) {

                    try {
                        OrderEvent order = objectMapper.readValue(
                                record.value(),
                                OrderEvent.class
                        );

                        processOrder(order);

                        TopicPartition partition = new TopicPartition(
                                record.topic(),
                                record.partition()
                        );

                        consumer.commitSync(
                                Map.of(
                                        partition,
                                        new OffsetAndMetadata(record.offset() + 1)
                                )
                        );

                        System.out.println(
                                "Committed offset: " + (record.offset() + 1)
                        );

                    } catch (Exception exception) {
                        System.err.println(
                                "Error processing order. Stopping consumer: "
                                        + exception.getMessage()
                        );
                        throw new RuntimeException(exception);
                    }
                }
            }

        } finally {
            consumer.close();
            System.out.println(serviceName + " stopped.");
        }
    }

    private void processOrder(OrderEvent order) {

        System.out.println("\n[" + serviceName + "] Processing order");
        System.out.println("Order ID: " + order.getOrderId());
        System.out.println("Restaurant: " + order.getRestaurantId());
        System.out.println("Customer: " + order.getCustomerName());
        System.out.println("Items: " + order.getItems());
        System.out.println("Status: " + order.getOrderStatus());
    }
}