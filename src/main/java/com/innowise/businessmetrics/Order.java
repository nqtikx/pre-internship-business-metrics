package com.innowise.businessmetrics;

import java.time.LocalDateTime;
import java.util.List;

public class Order {
    private final String orderId;
    private final LocalDateTime orderDate;
    private final Customer customer;
    private final List<OrderItem> items;
    private final OrderStatus status;

    public Order(String orderId, LocalDateTime orderDate, Customer customer,
        List<OrderItem> items, OrderStatus status) {
        this.orderId = orderId;
        this.orderDate = orderDate;
        this.customer = customer;
        this.status = status;

        List<OrderItem> safeItems = List.of();
        if (items != null) {
            safeItems = List.copyOf(items);
        }
        this.items = safeItems;
    }

    public String getOrderId() {
        return orderId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public OrderStatus getStatus() {
        return status;
    }
}
