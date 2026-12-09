package com.rsl.rabbitmq_assignment.controller;

import java.util.Map;

import com.rsl.rabbitmq_assignment.model.Order;
import com.rsl.rabbitmq_assignment.producer.OrderPublisher;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderPublisher orderPublisher;

    public OrderController(OrderPublisher orderPublisher) {
        this.orderPublisher = orderPublisher;
    }

    @PostMapping
    public ResponseEntity<?> placeOrder(
            @RequestBody OrderRequest request) {

        if (request.getCategory() == null
                || request.getCategory().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Category is required"));
        }

        if (request.getQuantity() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Quantity is required"));
        }

        try {
            String category = request.getCategory()
                    .trim()
                    .toLowerCase();

            Order order = new Order(
                    category,
                    request.getQuantity()
            );

            orderPublisher.publishOrder(order);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message", "Order placed successfully",
                            "orderId", order.getOrderId()
                    ));

        } catch (Exception exception) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error", "Unable to publish order"
                    ));
        }
    }

    public static class OrderRequest {

        private String category;
        private Integer quantity;

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
}