# Restaurant Order Processing System using Apache Kafka

## 1. Project Overview

This project demonstrates an event-driven restaurant order processing system using Apache Kafka, Java, Maven and Docker.

The system supports two restaurant outlets:

- RESTAURANT-101
- RESTAURANT-102

When a customer places an order, the Order Producer publishes an event to the Kafka topic `restaurant.orders.created`.

Three independent consumer services subscribe to the same topic and process each order:

1. **Kitchen Service** – Processes orders for kitchen preparation.
2. **Inventory Service** – Processes orders for inventory management.
3. **Customer Notification Service** – Processes orders for customer notifications.

Each service uses a separate Kafka consumer group, allowing all three services to receive and process the same events independently.

## 2. Technologies Used

- Java 21
- Apache Kafka 4.1.1
- Kafka Java Client
- Maven
- Docker and Docker Compose
- Jackson for JSON serialization

## 3. Project Structure

```text
Kafka-Assignment/
├── docker-compose.yml
├── pom.xml
└── src/
    └── main/
        └── java/
            └── com/rsl/kafka/
                ├── config/
                │   ├── KafkaConsumerConfig.java
                │   └── KafkaProducerConfig.java
                ├── consumer/
                │   ├── CustomerNotificationConsumer.java
                │   ├── InventoryConsumer.java
                │   ├── KitchenConsumer.java
                │   └── OrderConsumer.java
                ├── model/
                │   └── OrderEvent.java
                └── producer/
                    ├── OrderProducer.java
                    └── OrderProducerApp.java
```

## 4. Prerequisites

Ensure the following tools are installed:

- Java 21
- Maven
- Docker Desktop
- Docker Compose

Verify the installations:

```bash
java -version
mvn -version
docker --version
docker compose version
```

## 5. Start Kafka

Navigate to the project directory:

```bash
cd Kafka-Assignment
```

Start the Kafka broker using Docker Compose:

```bash
docker compose up -d
```

Verify that the Kafka container is running:

```bash
docker ps
```

The Kafka broker is available at:

```text
localhost:9092
```

## 6. Create the Kafka Topic

Create the topic `restaurant.orders.created` with three partitions:

```bash
docker exec kafka-broker /opt/kafka/bin/kafka-topics.sh --create \
--topic restaurant.orders.created \
--bootstrap-server localhost:9092 \
--partitions 3 \
--replication-factor 1
```

Verify the topic configuration:

```bash
docker exec kafka-broker /opt/kafka/bin/kafka-topics.sh --describe \
--topic restaurant.orders.created \
--bootstrap-server localhost:9092
```

The topic has three partitions and a replication factor of one.

## 7. Order Event Structure

Each order event contains the following fields:

| Field | Description |
|---|---|
| order_id | Unique identifier for the order |
| restaurant_id | Restaurant outlet identifier |
| customer_name | Customer's name |
| items | List of ordered items |
| order_time | Time when the order was placed |
| order_status | Current order status |

Example event:

```json
{
  "orderId": "example-order-id",
  "restaurantId": "RESTAURANT-101",
  "customerName": "Alice",
  "items": ["Burger", "Fries"],
  "orderTime": "2026-12-07T10:00:00Z",
  "orderStatus": "PLACED"
}
```

## 8. Run the Order Producer

The producer accepts three command-line arguments:

1. Restaurant ID
2. Customer name
3. Comma-separated list of items

Run the following commands from the project directory.

**Publish an order for RESTAURANT-101:**

```bash
mvn exec:java -Dexec.mainClass="com.rsl.kafka.producer.OrderProducerApp" -Dexec.args="RESTAURANT-101 Alice Burger,Fries"
```

**Publish an order for RESTAURANT-102:**

```bash
mvn exec:java -Dexec.mainClass="com.rsl.kafka.producer.OrderProducerApp" -Dexec.args="RESTAURANT-102 Bob Pizza,Pasta"
```

The producer generates a unique order ID and timestamp for every order.

The `restaurant_id` is used as the Kafka message key. This ensures that orders from the same restaurant are consistently routed to the same partition when using the same partitioning configuration and partition count.

The producer displays the order ID, restaurant ID, partition and offset after publishing an event.

## 9. Run the Consumer Services

Run each consumer in a separate terminal from the project directory.

**Kitchen Service:**

```bash
mvn exec:java -Dexec.mainClass="com.rsl.kafka.consumer.KitchenConsumer"
```

Consumer group:

```text
kitchen-service-group
```

**Inventory Service:**

```bash
mvn exec:java -Dexec.mainClass="com.rsl.kafka.consumer.InventoryConsumer"
```

Consumer group:

```text
inventory-service-group
```

**Customer Notification Service:**

```bash
mvn exec:java -Dexec.mainClass="com.rsl.kafka.consumer.CustomerNotificationConsumer"
```

Consumer group:

```text
customer-notification-group
```

All three services subscribe to the same Kafka topic:

```text
restaurant.orders.created
```

Since each service has a different consumer group, every service independently receives the published order events.

## 10. Verify Consumer Groups

List all consumer groups:

```bash
docker exec kafka-broker /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --list
```

Check the Kitchen Service group:

```bash
docker exec kafka-broker /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group kitchen-service-group
```

Check the Inventory Service group:

```bash
docker exec kafka-broker /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group inventory-service-group
```

Check the Customer Notification Service group:

```bash
docker exec kafka-broker /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group customer-notification-group
```

The output displays the current offset, log-end offset and lag for each partition.

A lag of zero indicates that the consumer group has caught up with the available messages.

## 11. Demonstrate Failure Isolation and Recovery

This demonstration verifies that one consumer service can stop without affecting the other services.

### Step 1: Stop Kitchen Service

Go to the Kitchen Service terminal and press `Ctrl + C`.

Keep Inventory Service and Customer Notification Service running.

### Step 2: Publish New Orders

Publish an order for RESTAURANT-101:

```bash
mvn exec:java -Dexec.mainClass="com.rsl.kafka.producer.OrderProducerApp" -Dexec.args="RESTAURANT-101 Eve Salad,Tea"
```

Publish an order for RESTAURANT-102:

```bash
mvn exec:java -Dexec.mainClass="com.rsl.kafka.producer.OrderProducerApp" -Dexec.args="RESTAURANT-102 Frank Wrap,Lemonade"
```

### Step 3: Verify Other Consumers

Inventory Service and Customer Notification Service continue processing both new orders while Kitchen Service is stopped.

### Step 4: Verify Consumer Offsets

Check the Kitchen Service group:

```bash
docker exec kafka-broker /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group kitchen-service-group
```

The Kitchen Service group should show a lag while it is stopped.

The other two groups should have processed the new events and caught up.

### Step 5: Restart Kitchen Service

Run:

```bash
mvn exec:java -Dexec.mainClass="com.rsl.kafka.consumer.KitchenConsumer"
```

Kitchen Service resumes from its previously committed offsets and processes the pending orders.

This demonstrates failure isolation and recovery using Kafka consumer offsets.

## 12. Demonstrate Message Replay

Kafka allows a consumer group to replay previously published messages by resetting its offsets.

### Step 1: Stop Customer Notification Service

Press `Ctrl + C` in the Customer Notification Service terminal.

Wait until Kafka detects that the consumer group has no active members.

Verify:

```bash
docker exec kafka-broker /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group customer-notification-group
```

### Step 2: Reset Offsets

Reset the group's offsets to the beginning of the topic:

```bash
docker exec kafka-broker /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --group customer-notification-group --topic restaurant.orders.created --reset-offsets --to-earliest --execute
```

This resets the offsets to zero for the topic's partitions.

### Step 3: Restart Customer Notification Service

```bash
mvn exec:java -Dexec.mainClass="com.rsl.kafka.consumer.CustomerNotificationConsumer"
```

The service processes all previously published orders again from the beginning.

This demonstrates Kafka message replay using consumer group offset management.

## 13. Stop Kafka

To stop the Kafka broker and its container:

```bash
docker compose down
```

To stop Kafka and delete its persisted data volume:

```bash
docker compose down -v
```

**Note:** The second command deletes the Kafka data stored in the Docker volume. Use it only when you want to start with a clean Kafka environment.