package com.innowise.businessmetrics;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class OrderReport {
  private final List<String> uniqueCities;
  private final double totalDeliveredIncome;
  private final Optional<String> mostPopularProduct;
  private final double averageDeliveredCheck;
  private final Set<Customer> customersWithMoreThan5Orders;

  public OrderReport(
      List<String> uniqueCities,
      double totalDeliveredIncome,
      Optional<String> mostPopularProduct,
      double averageDeliveredCheck,
      Set<Customer> customersWithMoreThan5Orders
  ) {
    this.uniqueCities = uniqueCities;
    this.totalDeliveredIncome = totalDeliveredIncome;
    this.mostPopularProduct = mostPopularProduct;
    this.averageDeliveredCheck = averageDeliveredCheck;
    this.customersWithMoreThan5Orders = customersWithMoreThan5Orders;
  }

  public List<String> getUniqueCities() {
    return uniqueCities;
  }

  public double getTotalDeliveredIncome() {
    return totalDeliveredIncome;
  }

  public Optional<String> getMostPopularProduct() {
    return mostPopularProduct;
  }

  public double getAverageDeliveredCheck() {
    return averageDeliveredCheck;
  }

  public Set<Customer> getCustomersWithMoreThan5Orders() {
    return customersWithMoreThan5Orders;
  }
}
