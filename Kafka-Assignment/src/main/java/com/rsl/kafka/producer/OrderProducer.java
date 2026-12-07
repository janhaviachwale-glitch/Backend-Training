package com.rsl.kafka.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rsl.kafka.config.KafkaProducerConfig;
import com.rsl.kafka.model.OrderEvent;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;

import java.util.Properties;
import java.util.concurrent.Future;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;

public class OrderProducer {

    private static final String TOPIC = "restaurant.orders.created";

    private final KafkaProducer<String, String> producer;
    private final ObjectMapper objectMapper;

    public OrderProducer() {
        Properties properties =
                KafkaProducerConfig.getProducerProperties();

        this.producer = new KafkaProducer<>(properties);
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(
                SerializationFeature.WRITE_DATES_AS_TIMESTAMPS
        );
    }

    public void publishOrder(OrderEvent order) {
        try {
            String orderJson = objectMapper.writeValueAsString(order);

            ProducerRecord<String, String> record =
                    new ProducerRecord<>(
                            TOPIC,
                            order.getRestaurantId(),
                            orderJson
                    );

            Future<RecordMetadata> future = producer.send(
                    record,
                    (metadata, exception) -> {
                        if (exception != null) {
                            System.err.println(
                                    "Failed to publish order: "
                                            + exception.getMessage()
                            );
                            return;
                        }

                        System.out.println(
                                "Order published successfully!"
                        );
                        System.out.println(
                                "Order ID: " + order.getOrderId()
                        );
                        System.out.println(
                                "Restaurant ID: " + order.getRestaurantId()
                        );
                        System.out.println(
                                "Partition: " + metadata.partition()
                        );
                        System.out.println(
                                "Offset: " + metadata.offset()
                        );
                    }
            );

            future.get();

        } catch (Exception exception) {
            System.err.println(
                    "Error publishing order: "
                            + exception.getMessage()
            );
        }
    }

    public void close() {
        producer.close();
    }
}