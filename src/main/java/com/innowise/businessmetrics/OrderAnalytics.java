package com.innowise.businessmetrics;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class OrderAnalytics {

    private OrderAnalytics() {
    }

    public static OrderReport calculateAllMetrics(List<Order> orders) {
        List<Order> safeOrders = List.of();
        if (orders != null) {
            safeOrders = orders;
        }

        List<String> cities = safeOrders.stream()
            .map(Order::getCustomer)
            .filter(customer -> customer != null)
            .map(Customer::getCity)
            .filter(city -> city != null && !city.isBlank())
            .map(String::trim)
            .distinct()
            .collect(Collectors.toList());

        List<Order> deliveredOrders = safeOrders.stream()
            .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
            .collect(Collectors.toList());

        double deliveredIncome = deliveredOrders.stream()
            .flatMap(order -> order.getItems().stream())
            .collect(Collectors.summingDouble(OrderItem::getTotalPrice));

        long deliveredOrdersCount = deliveredOrders.size();

        double avgDeliveredCheck = 0.0;
        if (deliveredOrdersCount > 0) {
            avgDeliveredCheck = deliveredIncome / deliveredOrdersCount;
        }

        Map<String, Integer> qtyByProduct = safeOrders.stream()
            .flatMap(order -> order.getItems().stream())
            .filter(item -> item.getProductName() != null && !item.getProductName().isBlank())
            .collect(Collectors.groupingBy(
                OrderItem::getProductName,
                Collectors.summingInt(OrderItem::getQuantity)
            ));

        Optional<String> mostPopularProduct = qtyByProduct.entrySet().stream()
            .max(Comparator.comparingInt(Map.Entry::getValue))
            .map(Map.Entry::getKey);

        Map<String, Long> ordersCountByCustomerId = safeOrders.stream()
            .map(Order::getCustomer)
            .filter(customer -> customer != null)
            .map(Customer::getCustomerId)
            .filter(customerId -> customerId != null && !customerId.isBlank())
            .collect(Collectors.groupingBy(
                customerId -> customerId,
                Collectors.counting()
            ));

        Map<String, Customer> customerById = safeOrders.stream()
            .map(Order::getCustomer)
            .filter(customer -> customer != null)
            .filter(customer -> customer.getCustomerId() != null && !customer.getCustomerId().isBlank())
            .collect(Collectors.toMap(
                Customer::getCustomerId,
                customer -> customer,
                (left, right) -> left
            ));

        Set<Customer> customersMoreThan5 = ordersCountByCustomerId.entrySet().stream()
            .filter(entry -> entry.getValue() > 5)
            .map(entry -> customerById.get(entry.getKey()))
            .filter(customer -> customer != null)
            .collect(Collectors.toSet());

        return new OrderReport(
            cities,
            deliveredIncome,
            mostPopularProduct,
            avgDeliveredCheck,
            customersMoreThan5
        );
    }
}
