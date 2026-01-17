package com.owasp.ecommerce.config;

import com.owasp.ecommerce.model.*;
import com.owasp.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initDatabase(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository) {

        return args -> {
            log.info("Initializing demo data...");

            // Create Admin User
            User admin = User.builder()
                    .email("admin@owasp.demo")
                    .password(passwordEncoder.encode("Admin123!"))
                    .firstName("Admin")
                    .lastName("User")
                    .roles(Set.of(Role.ADMIN))
                    .enabled(true)
                    .build();
            admin = userRepository.save(admin);
            log.info("Created admin user: {}", admin.getEmail());

            // Create Customer Users
            User customer1 = User.builder()
                    .email("john@example.com")
                    .password(passwordEncoder.encode("Customer123!"))
                    .firstName("John")
                    .lastName("Doe")
                    .phone("+1234567890")
                    .address("123 Main St, New York, NY 10001")
                    .roles(Set.of(Role.CUSTOMER))
                    .enabled(true)
                    .build();
            customer1 = userRepository.save(customer1);

            User customer2 = User.builder()
                    .email("jane@example.com")
                    .password(passwordEncoder.encode("Customer123!"))
                    .firstName("Jane")
                    .lastName("Smith")
                    .phone("+0987654321")
                    .address("456 Oak Ave, Los Angeles, CA 90001")
                    .roles(Set.of(Role.CUSTOMER))
                    .enabled(true)
                    .build();
            customer2 = userRepository.save(customer2);
            log.info("Created {} customer users", 2);

            // Create Categories
            Category electronics = Category.builder()
                    .name("Electronics")
                    .description("Gadgets, devices, and electronic accessories")
                    .build();
            electronics = categoryRepository.save(electronics);

            Category clothing = Category.builder()
                    .name("Clothing")
                    .description("Fashion apparel for all occasions")
                    .build();
            clothing = categoryRepository.save(clothing);

            Category books = Category.builder()
                    .name("Books")
                    .description("Literature, textbooks, and educational materials")
                    .build();
            books = categoryRepository.save(books);

            Category home = Category.builder()
                    .name("Home & Garden")
                    .description("Furniture, decor, and gardening supplies")
                    .build();
            home = categoryRepository.save(home);
            log.info("Created {} categories", 4);

            // Create Products
            List<Product> products = List.of(
                    Product.builder()
                            .name("Wireless Bluetooth Headphones")
                            .description("Premium noise-canceling wireless headphones with 30-hour battery life")
                            .price(new BigDecimal("149.99"))
                            .stockQuantity(50)
                            .sku("ELEC-001")
                            .imageUrl("https://via.placeholder.com/400x300?text=Headphones")
                            .category(electronics)
                            .active(true)
                            .build(),
                    Product.builder()
                            .name("Smart Watch Pro")
                            .description("Advanced fitness tracking smartwatch with heart rate monitor and GPS")
                            .price(new BigDecimal("299.99"))
                            .stockQuantity(30)
                            .sku("ELEC-002")
                            .imageUrl("https://via.placeholder.com/400x300?text=SmartWatch")
                            .category(electronics)
                            .active(true)
                            .build(),
                    Product.builder()
                            .name("USB-C Laptop Charger")
                            .description("Universal 100W USB-C charger compatible with most laptops")
                            .price(new BigDecimal("49.99"))
                            .stockQuantity(100)
                            .sku("ELEC-003")
                            .imageUrl("https://via.placeholder.com/400x300?text=Charger")
                            .category(electronics)
                            .active(true)
                            .build(),
                    Product.builder()
                            .name("Classic Cotton T-Shirt")
                            .description("Comfortable 100% cotton t-shirt in various colors")
                            .price(new BigDecimal("24.99"))
                            .stockQuantity(200)
                            .sku("CLTH-001")
                            .imageUrl("https://via.placeholder.com/400x300?text=TShirt")
                            .category(clothing)
                            .active(true)
                            .build(),
                    Product.builder()
                            .name("Slim Fit Jeans")
                            .description("Modern slim fit denim jeans with stretch comfort")
                            .price(new BigDecimal("59.99"))
                            .stockQuantity(75)
                            .sku("CLTH-002")
                            .imageUrl("https://via.placeholder.com/400x300?text=Jeans")
                            .category(clothing)
                            .active(true)
                            .build(),
                    Product.builder()
                            .name("OWASP Web Security Testing Guide")
                            .description("Comprehensive guide to web application security testing")
                            .price(new BigDecimal("45.00"))
                            .stockQuantity(25)
                            .sku("BOOK-001")
                            .imageUrl("https://via.placeholder.com/400x300?text=SecurityBook")
                            .category(books)
                            .active(true)
                            .build(),
                    Product.builder()
                            .name("Clean Code: A Handbook")
                            .description("Best practices for writing maintainable software")
                            .price(new BigDecimal("39.99"))
                            .stockQuantity(40)
                            .sku("BOOK-002")
                            .imageUrl("https://via.placeholder.com/400x300?text=CleanCode")
                            .category(books)
                            .active(true)
                            .build(),
                    Product.builder()
                            .name("Ergonomic Office Chair")
                            .description("Adjustable ergonomic chair with lumbar support")
                            .price(new BigDecimal("349.99"))
                            .stockQuantity(15)
                            .sku("HOME-001")
                            .imageUrl("https://via.placeholder.com/400x300?text=Chair")
                            .category(home)
                            .active(true)
                            .build());
            productRepository.saveAll(products);
            log.info("Created {} products", products.size());

            // Create Sample Orders
            Product headphones = products.get(0);
            Product tshirt = products.get(3);

            Order order1 = Order.builder()
                    .orderNumber("ORD-DEMO-001")
                    .user(customer1)
                    .shippingAddress("123 Main St, New York, NY 10001")
                    .paymentMethod("Credit Card")
                    .status(OrderStatus.DELIVERED)
                    .totalAmount(new BigDecimal("174.98"))
                    .build();
            order1.addItem(OrderItem.builder()
                    .product(headphones)
                    .quantity(1)
                    .unitPrice(headphones.getPrice())
                    .build());
            order1.addItem(OrderItem.builder()
                    .product(tshirt)
                    .quantity(1)
                    .unitPrice(tshirt.getPrice())
                    .build());
            orderRepository.save(order1);

            Order order2 = Order.builder()
                    .orderNumber("ORD-DEMO-002")
                    .user(customer2)
                    .shippingAddress("456 Oak Ave, Los Angeles, CA 90001")
                    .paymentMethod("PayPal")
                    .status(OrderStatus.PROCESSING)
                    .totalAmount(new BigDecimal("299.99"))
                    .build();
            order2.addItem(OrderItem.builder()
                    .product(products.get(1))
                    .quantity(1)
                    .unitPrice(products.get(1).getPrice())
                    .build());
            orderRepository.save(order2);
            log.info("Created {} sample orders", 2);

            log.info("========================================");
            log.info("DEMO DATA INITIALIZATION COMPLETE");
            log.info("========================================");
            log.info("Admin Login: admin@owasp.demo / Admin123!");
            log.info("Customer 1: john@example.com / Customer123!");
            log.info("Customer 2: jane@example.com / Customer123!");
            log.info("========================================");
        };
    }
}
