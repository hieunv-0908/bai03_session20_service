package app.product.ex03.config;

import app.product.ex03.entity.AppUser;
import app.product.ex03.entity.OrderItem;
import app.product.ex03.entity.Product;
import app.product.ex03.entity.PurchaseOrder;
import app.product.ex03.repository.AppUserRepository;
import app.product.ex03.repository.OrderItemRepository;
import app.product.ex03.repository.ProductRepository;
import app.product.ex03.repository.PurchaseOrderRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Configuration
public class DataInitializationConfig {

    @Bean
    public CommandLineRunner initializeData(AppUserRepository appUserRepository,
                                            ProductRepository productRepository,
                                            PurchaseOrderRepository purchaseOrderRepository,
                                            OrderItemRepository orderItemRepository,
                                            PasswordEncoder passwordEncoder) {
        return args -> {
            // Initialize users
            if (appUserRepository.count() == 0) {
                AppUser user1 = AppUser.builder()
                        .username("john_doe")
                        .password(passwordEncoder.encode("password123"))
                        .email("john@example.com")
                        .build();

                AppUser user2 = AppUser.builder()
                        .username("jane_smith")
                        .password(passwordEncoder.encode("password456"))
                        .email("jane@example.com")
                        .build();

                appUserRepository.save(user1);
                appUserRepository.save(user2);

                // Initialize products
                Product product1 = Product.builder()
                        .name("Laptop")
                        .price(new BigDecimal("999.99"))
                        .build();

                Product product2 = Product.builder()
                        .name("Mouse")
                        .price(new BigDecimal("29.99"))
                        .build();

                Product product3 = Product.builder()
                        .name("Keyboard")
                        .price(new BigDecimal("79.99"))
                        .build();

                Product product4 = Product.builder()
                        .name("Monitor")
                        .price(new BigDecimal("299.99"))
                        .build();

                productRepository.save(product1);
                productRepository.save(product2);
                productRepository.save(product3);
                productRepository.save(product4);

                // Initialize purchase orders for user1
                PurchaseOrder order1 = PurchaseOrder.builder()
                        .orderDate(LocalDateTime.now().minusDays(10))
                        .status(PurchaseOrder.OrderStatus.COMPLETED)
                        .user(user1)
                        .build();
                purchaseOrderRepository.save(order1);

                OrderItem item1 = OrderItem.builder()
                        .quantity(1)
                        .unitPrice(new BigDecimal("999.99"))
                        .order(order1)
                        .product(product1)
                        .build();
                orderItemRepository.save(item1);

                OrderItem item2 = OrderItem.builder()
                        .quantity(2)
                        .unitPrice(new BigDecimal("29.99"))
                        .order(order1)
                        .product(product2)
                        .build();
                orderItemRepository.save(item2);

                PurchaseOrder order2 = PurchaseOrder.builder()
                        .orderDate(LocalDateTime.now().minusDays(5))
                        .status(PurchaseOrder.OrderStatus.COMPLETED)
                        .user(user1)
                        .build();
                purchaseOrderRepository.save(order2);

                OrderItem item3 = OrderItem.builder()
                        .quantity(1)
                        .unitPrice(new BigDecimal("79.99"))
                        .order(order2)
                        .product(product3)
                        .build();
                orderItemRepository.save(item3);

                OrderItem item4 = OrderItem.builder()
                        .quantity(1)
                        .unitPrice(new BigDecimal("299.99"))
                        .order(order2)
                        .product(product4)
                        .build();
                orderItemRepository.save(item4);

                PurchaseOrder order3 = PurchaseOrder.builder()
                        .orderDate(LocalDateTime.now())
                        .status(PurchaseOrder.OrderStatus.PENDING)
                        .user(user1)
                        .build();
                purchaseOrderRepository.save(order3);

                OrderItem item5 = OrderItem.builder()
                        .quantity(1)
                        .unitPrice(new BigDecimal("29.99"))
                        .order(order3)
                        .product(product2)
                        .build();
                orderItemRepository.save(item5);

                // Initialize purchase orders for user2
                PurchaseOrder order4 = PurchaseOrder.builder()
                        .orderDate(LocalDateTime.now().minusDays(3))
                        .status(PurchaseOrder.OrderStatus.COMPLETED)
                        .user(user2)
                        .build();
                purchaseOrderRepository.save(order4);

                OrderItem item6 = OrderItem.builder()
                        .quantity(1)
                        .unitPrice(new BigDecimal("299.99"))
                        .order(order4)
                        .product(product4)
                        .build();
                orderItemRepository.save(item6);
            }
        };
    }
}

