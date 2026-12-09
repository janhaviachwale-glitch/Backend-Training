package com.rsl.rabbitmq_assignment.model;

import java.util.UUID;

public class Order {

    private String orderId;
    private String category;
    private int quantity;

    public Order() {
    }

    public Order(String category, int quantity) {
        this.orderId = "ORD-" + UUID.randomUUID();
        this.category = category;
        this.quantity = quantity;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}