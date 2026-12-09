# E-Commerce Order Processing System using RabbitMQ

## 1. Project Overview

This project demonstrates an event-driven E-Commerce Order Processing System using Spring Boot, React and RabbitMQ.

When a customer places an order through the React frontend, the backend publishes an order event to a RabbitMQ Topic Exchange. Based on the routing key, the message is delivered to the appropriate consumer services.

The system includes:

- **Order Service:** Accepts customer orders and publishes messages to RabbitMQ.
- **Inventory Service:** Processes orders and simulates stock reservation.
- **Analytics Service:** Receives and records electronics orders.
- **Error Logger:** Receives rejected messages through the Dead Letter Queue.

The project demonstrates message routing, asynchronous processing, manual acknowledgements, idempotency and dead-letter handling.

## 2. Technology Stack

| Component | Technology |
|---|---|
| Frontend | React, Vite, JavaScript |
| Backend | Java 21, Spring Boot |
| Messaging | RabbitMQ |
| Message Exchange | Topic Exchange |
| API | REST API |
| Build Tool | Maven |
| Containerization | Docker |

## 3. System Architecture

The application follows an event-driven architecture.

### Order Processing Flow

1. The customer selects a product category and quantity in the React frontend.
2. The frontend sends a POST request to the Spring Boot backend.
3. The Order Service generates a unique order ID.
4. The publisher sends the order message to `orders_exchange`.
5. RabbitMQ routes the message based on its routing key.
6. Inventory Service receives orders from all supported categories.
7. Analytics Service receives only electronics orders.
8. Invalid orders are rejected and routed to the Dead Letter Exchange.
9. Error Logger consumes and logs rejected messages.

### RabbitMQ Architecture

**Main Exchange:** `orders_exchange`

- Exchange type: Topic
- Inventory binding: `order.created.*`
- Analytics binding: `order.created.electronics`

**Dead Letter Exchange:** `orders_dlx`

- Exchange type: Direct
- Dead Letter Queue: `orders_dlq`
- Dead-letter routing key: `orders_dlq`

### Message Routing

| Routing Key | Inventory Service | Analytics Service |
|---|---|---|
| `order.created.electronics` | Yes | Yes |
| `order.created.clothing` | Yes | No |
| `order.created.furniture` | Yes | No |

## 4. Project Components

### Order Publisher

- Accepts incoming order requests.
- Generates a unique order ID.
- Creates the routing key using the product category.
- Publishes JSON messages to `orders_exchange`.
- Includes the order ID in the message properties.

### Inventory Service

- Listens to `inventory_queue`.
- Receives orders from all categories.
- Simulates stock reservation.
- Rejects orders with invalid quantities.
- Uses an in-memory Set to prevent duplicate processing.
- Manually acknowledges successfully processed messages.

### Analytics Service

- Listens to `analytics_queue`.
- Receives only electronics orders.
- Records electronics sales.
- Uses an in-memory Set to prevent duplicate processing.
- Manually acknowledges processed messages.

### Error Logger

- Listens to `orders_dlq`.
- Receives messages rejected by Inventory Service.
- Logs the invalid order ID.
- Acknowledges successfully processed dead-letter messages.

## 5. Message Handling Features

### Manual Acknowledgement

Manual acknowledgement is configured using:

`spring.rabbitmq.listener.simple.acknowledge-mode=manual`

Consumers explicitly acknowledge successfully processed messages using `basicAck()`.

Invalid messages are rejected using `basicReject()` without requeueing.

### Fair Dispatch

Prefetch is configured to `1`:

`spring.rabbitmq.listener.simple.prefetch=1`

This limits the number of unacknowledged messages delivered to a consumer at a time.

### Idempotency

Inventory and Analytics maintain separate in-memory Sets of processed order IDs.

Before processing a message, each consumer checks whether the order ID has already been processed.

Duplicate messages are skipped and acknowledged.

**Note:** The in-memory Sets provide duplicate protection only while the application is running. The processed IDs are not persisted across application restarts.

### Dead Letter Exchange

The Inventory queue is configured with:

- `x-dead-letter-exchange`: `orders_dlx`
- `x-dead-letter-routing-key`: `orders_dlq`

Invalid orders are rejected without requeueing and are routed to the Dead Letter Queue.

## 6. Prerequisites

Install the following tools:

- Java 21
- Node.js and npm
- Docker
- Git

## 7. Running the Application

### Step 1: Start RabbitMQ

Run RabbitMQ using Docker:

```bash
docker run -d \
  --name rabbitmq \
  -p 5672:5672 \
  -p 15672:15672 \
  rabbitmq:management
```

Open the RabbitMQ Management Dashboard:

http://localhost:15672

Default credentials:

- Username: `guest`
- Password: `guest`

### Step 2: Start the Backend

Navigate to the project root:

```bash
cd rabbitmq-assignment
```

Run the Spring Boot application:

```bash
./mvnw spring-boot:run
```

Backend URL:

http://localhost:8080

### Step 3: Start the Frontend

Open another terminal:

```bash
cd rabbitmq-assignment/frontend
```

Install dependencies:

```bash
npm install
```

Start the React development server:

```bash
npm run dev
```

Frontend URL:

http://localhost:5173

## 8. API Details

### Place an Order

**Endpoint:**

`POST /api/orders`

**Full URL:**

`http://localhost:8080/api/orders`

**Request Headers:**

`Content-Type: application/json`

**Sample Request:**

```json
{
  "category": "electronics",
  "quantity": 2
}
```

**Sample Successful Response:**

```json
{
  "message": "Order placed successfully",
  "orderId": "ORD-generated-unique-id"
}
```

The API returns HTTP status `201 Created` after successfully publishing the order.

## 9. Testing Scenarios

The following scenarios were tested successfully.

### Test 1: Electronics Order

Request:
- Category: electronics
- Quantity: 2

Expected behavior:
- Publisher sends the message using `order.created.electronics`.
- Inventory Service reserves stock.
- Analytics Service records the electronics sale.

### Test 2: Clothing Order

Request:
- Category: clothing
- Quantity: 3

Expected behavior:
- Publisher sends the message using `order.created.clothing`.
- Inventory Service reserves stock.
- Analytics Service does not receive the message.

### Test 3: Invalid Quantity

Request:

```json
{
  "category": "clothing",
  "quantity": -1
}
```

Expected behavior:
- Inventory Service rejects the invalid order.
- RabbitMQ routes the message to `orders_dlx`.
- Error Logger receives the message from `orders_dlq`.

### Test 4: Duplicate Order Handling

The same order message was published twice using the same order ID.

Expected behavior:
- First delivery is processed.
- Second delivery is identified as a duplicate.
- Duplicate processing is skipped.
- Both messages are acknowledged.

This was verified independently for Inventory and Analytics.

### Test 5: RabbitMQ Configuration

Verified through the RabbitMQ Management Dashboard:

- `orders_exchange` exists as a Topic Exchange.
- `orders_dlx` exists as a Direct Exchange.
- `inventory_queue` is configured with DLX and DLK arguments.
- `analytics_queue` is bound to the electronics routing key.
- `orders_dlq` receives dead-letter messages.
- All expected routing-key bindings are configured.

## 10. Conclusion

This project demonstrates an event-driven order processing system using RabbitMQ Topic Exchange.

It covers category-based message routing, independent consumer services, asynchronous message processing, manual acknowledgements, fair dispatch, duplicate-message handling and dead-letter processing.

The React frontend provides an interface for placing orders, while the Spring Boot backend manages order publishing and message consumption through RabbitMQ.