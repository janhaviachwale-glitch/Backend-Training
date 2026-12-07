package com.rsl.kafka.model;

import java.time.Instant;
import java.util.List;

public class OrderEvent {

    private String orderId;
    private String restaurantId;
    private String customerName;
    private List<String> items;
    private Instant orderTime;
    private String orderStatus;

    public OrderEvent() {
    }

    public OrderEvent(
            String orderId,
            String restaurantId,
            String customerName,
            List<String> items,
            Instant orderTime,
            String orderStatus) {
        this.orderId = orderId;
        this.restaurantId = restaurantId;
        this.customerName = customerName;
        this.items = items;
        this.orderTime = orderTime;
        this.orderStatus = orderStatus;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getRestaurantId() {
        return restaurantId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<String> getItems() {
        return items;
    }

    public Instant getOrderTime() {
        return orderTime;
    }

    public String getOrderStatus() {
        return orderStatus;
    }
}