import com.innowise.businessmetrics.Category;
import com.innowise.businessmetrics.Customer;
import com.innowise.businessmetrics.Order;
import com.innowise.businessmetrics.OrderAnalytics;
import com.innowise.businessmetrics.OrderItem;
import com.innowise.businessmetrics.OrderReport;
import com.innowise.businessmetrics.OrderStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class OrderMetricsTest {

    private List<Order> sampleOrders;

    private Customer c1a;
    private Customer c1b;
    private Customer c2;
    private Customer c3;
    private Customer c4;

    @BeforeEach
    void setup() {
        LocalDateTime base = LocalDateTime.of(2026, 1, 6, 12, 0);

        c1a = new Customer("C1", "Артём Пловец", "artem.plovec@yandex.tu", base.minusDays(100), 25, "Минск");
        c1b = new Customer("C1", "Артём Свиминг", "artem.swimming@post.ru", base.minusDays(50), 25, "Минск");
        c2 = new Customer("C2", "Наталья Добрая", "n.dobray@tut.by", base.minusDays(90), 30, "Гродно");
        c3 = new Customer("C3", "Илья Злой", "ilya.zloy@mail.ru", base.minusDays(10), 22, "Брест");
        c4 = new Customer("C4", "Ольга Крутая", "o.kryt@gmail.com", base.minusDays(5), 40, "Минск");

        sampleOrders = List.of(
                new Order("O1", base.minusDays(10), c1a,
                        List.of(
                                new OrderItem("Книга", 5, 10.0, Category.BOOKS),
                                new OrderItem("Смартфон", 1, 100.0, Category.ELECTRONICS)
                        ),
                        OrderStatus.DELIVERED),

                new Order("O2", base.minusDays(9), c1a,
                        List.of(
                                new OrderItem("Ноутбук", 1, 1000.0, Category.ELECTRONICS)
                        ),
                        OrderStatus.CANCELLED),

                new Order("O3", base.minusDays(8), c1b,
                        List.of(
                                new OrderItem("Книга", 6, 10.0, Category.BOOKS),
                                new OrderItem("Футболка", 2, 20.0, Category.CLOTHING)
                        ),
                        OrderStatus.DELIVERED),

                new Order("O4", base.minusDays(7), c2,
                        List.of(new OrderItem("Игрушка", 4, 5.0, Category.TOYS)),
                        OrderStatus.SHIPPED),

                new Order("O5", base.minusDays(6), c2,
                        List.of(new OrderItem("Игрушка", 3, 5.0, Category.TOYS)),
                        OrderStatus.PROCESSING),

                new Order("O6", base.minusDays(5), c3,
                        List.of(new OrderItem("Игрушка", 2, 5.0, Category.TOYS)),
                        OrderStatus.NEW),

                new Order("O7", base.minusDays(4), c3,
                        List.of(new OrderItem("Набор косметики", 3, 15.0, Category.BEAUTY)),
                        OrderStatus.DELIVERED),

                new Order("O8", base.minusDays(3), c4, List.of(), OrderStatus.NEW),

                new Order("O9", base.minusDays(2), c1a, null, OrderStatus.NEW),
                new Order("O10", base.minusDays(2), c1a, List.of(), OrderStatus.NEW),
                new Order("O11", base.minusDays(1), c1b, List.of(), OrderStatus.NEW),
                new Order("O12", base.minusDays(1), c1a, List.of(), OrderStatus.NEW),

                new Order("O13", base.minusDays(1), c4, List.of(), OrderStatus.CANCELLED)
        );
    }

    @Test
    void shouldReturnCorrectUniqueCities() {
        OrderReport report = OrderAnalytics.calculateAllMetrics(sampleOrders);

        List<String> cities = report.getUniqueCities();
        Set<String> unique = Set.copyOf(cities);

        assertEquals(3, cities.size());
        assertEquals(3, unique.size());

        assertTrue(unique.contains("Минск"));
        assertTrue(unique.contains("Гродно"));
        assertTrue(unique.contains("Брест"));
    }

    @Test
    void shouldReturnCorrectDeliveredIncome_cancelledIgnored() {
        OrderReport report = OrderAnalytics.calculateAllMetrics(sampleOrders);
        assertEquals(295.0, report.getTotalDeliveredIncome(), 0.0001);
    }

    @Test
    void shouldReturnMostPopularProductByQuantity() {
        OrderReport report = OrderAnalytics.calculateAllMetrics(sampleOrders);

        Optional<String> popular = report.getMostPopularProduct();
        assertTrue(popular.isPresent());
        assertEquals("Книга", popular.get());
    }

    @Test
    void shouldReturnCorrectAverageDeliveredCheck() {
        OrderReport report = OrderAnalytics.calculateAllMetrics(sampleOrders);
        assertEquals(98.3333333333, report.getAverageDeliveredCheck(), 0.0001);
    }

    @Test
    void shouldReturnCustomersWithMoreThan5Orders_asCustomerObjects() {
        OrderReport report = OrderAnalytics.calculateAllMetrics(sampleOrders);

        Set<Customer> customers = report.getCustomersWithMoreThan5Orders();
        assertEquals(1, customers.size());

        Customer only = customers.iterator().next();
        assertEquals("C1", only.getCustomerId());

        assertNotNull(only.getName());
        assertNotNull(only.getEmail());
        assertNotNull(only.getCity());
    }
}
