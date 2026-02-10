package kz.ser.order;


import kz.ser.order.application.implementations.OrderService;
import kz.ser.order.dao.models.Product;
import kz.ser.order.dao.repository.ProductRepository;
import kz.ser.order.infastructure.exceptions.ConflictException;
import kz.ser.order.web.dto.request.CreateOrderItem;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
@SpringBootTest
@Testcontainers
public class OrderConcurrencyTest {

    @Container
    public static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("testdb")
            .withUsername("user")
            .withPassword("pass");

    @DynamicPropertySource
    static void datasourceConfig(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void testConcurrentOrders() throws InterruptedException {
        // Создаем продукт с небольшим stock
        Product p = new Product();
        p.setName("Test Product");
        p.setSku("TP001");
        p.setStockTotal(10);
        p.setStockReserved(0);
        productRepository.save(p);

        int threads = 50;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Future<Boolean>> results = new ArrayList<>();

        for (int i = 0; i < threads; i++) {
            results.add(executor.submit(() -> {
                try {
                    orderService.create(List.of(new CreateOrderItem(p.getId(), 1)));
                    return true;
                } catch (ConflictException e) {
                    return false;
                }
            }));
        }

        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);

        long success = results.stream().filter(f -> {
            try { return f.get(); } catch(Exception e) { return false; }
        }).count();

        System.out.println("Успешно: " + success);
        System.out.println("Неуспешно: " + (threads - success));
    }
}
