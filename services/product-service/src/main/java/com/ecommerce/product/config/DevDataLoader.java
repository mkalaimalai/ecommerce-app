package com.ecommerce.product.config;

import com.ecommerce.product.domain.Category;
import com.ecommerce.product.domain.Product;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DevDataLoader implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            log.info("Dev data already loaded, skipping");
            return;
        }

        log.info("Loading dev sample data...");

        Category electronics = categoryRepository.save(Category.builder().name("Electronics").description("Electronic devices and gadgets").build());
        Category clothing = categoryRepository.save(Category.builder().name("Clothing").description("Apparel and fashion").build());
        Category books = categoryRepository.save(Category.builder().name("Books").description("Books and publications").build());
        Category home = categoryRepository.save(Category.builder().name("Home & Kitchen").description("Home and kitchen products").build());
        Category sports = categoryRepository.save(Category.builder().name("Sports").description("Sports and outdoor equipment").build());

        List<Product> products = List.of(
                Product.builder().name("Wireless Bluetooth Headphones").description("Premium noise-cancelling wireless headphones with 30-hour battery life and crystal-clear sound quality.")
                        .sku("SKU-ELEC-001").price(new BigDecimal("79.99")).categoryId(electronics.getId()).imageUrl("/products/headphones.jpg").build(),
                Product.builder().name("Smart Watch Pro").description("Advanced fitness tracking smartwatch with heart rate monitor, GPS, and 7-day battery life.")
                        .sku("SKU-ELEC-002").price(new BigDecimal("199.99")).categoryId(electronics.getId()).imageUrl("/products/smartwatch.jpg").build(),
                Product.builder().name("USB-C Hub Adapter").description("7-in-1 USB-C hub with HDMI, USB 3.0, SD card reader, and 100W power delivery.")
                        .sku("SKU-ELEC-003").price(new BigDecimal("34.99")).categoryId(electronics.getId()).imageUrl("/products/usbhub.jpg").build(),
                Product.builder().name("Portable Bluetooth Speaker").description("Waterproof portable speaker with 360-degree sound and 12-hour playtime.")
                        .sku("SKU-ELEC-004").price(new BigDecimal("49.99")).categoryId(electronics.getId()).imageUrl("/products/speaker.jpg").build(),
                Product.builder().name("Classic Cotton T-Shirt").description("Soft 100% organic cotton t-shirt available in multiple colors. Comfortable everyday wear.")
                        .sku("SKU-CLTH-001").price(new BigDecimal("24.99")).categoryId(clothing.getId()).imageUrl("/products/tshirt.jpg").build(),
                Product.builder().name("Denim Jacket").description("Vintage-style denim jacket with modern fit. Durable and stylish for any season.")
                        .sku("SKU-CLTH-002").price(new BigDecimal("89.99")).categoryId(clothing.getId()).imageUrl("/products/jacket.jpg").build(),
                Product.builder().name("Running Shoes").description("Lightweight running shoes with responsive cushioning and breathable mesh upper.")
                        .sku("SKU-SPRT-001").price(new BigDecimal("119.99")).categoryId(sports.getId()).imageUrl("/products/shoes.jpg").build(),
                Product.builder().name("Yoga Mat Premium").description("Extra thick non-slip yoga mat with alignment lines. Perfect for all yoga styles.")
                        .sku("SKU-SPRT-002").price(new BigDecimal("39.99")).categoryId(sports.getId()).imageUrl("/products/yogamat.jpg").build(),
                Product.builder().name("The Art of Programming").description("Comprehensive guide to modern software engineering practices and design patterns.")
                        .sku("SKU-BOOK-001").price(new BigDecimal("44.99")).categoryId(books.getId()).imageUrl("/products/book1.jpg").build(),
                Product.builder().name("Cooking Masterclass").description("Over 500 recipes from world-renowned chefs. From beginner to expert level.")
                        .sku("SKU-BOOK-002").price(new BigDecimal("29.99")).categoryId(books.getId()).imageUrl("/products/book2.jpg").build(),
                Product.builder().name("Stainless Steel Water Bottle").description("Double-walled insulated water bottle. Keeps drinks cold for 24 hours or hot for 12 hours.")
                        .sku("SKU-HOME-001").price(new BigDecimal("19.99")).categoryId(home.getId()).imageUrl("/products/bottle.jpg").build(),
                Product.builder().name("Non-Stick Cookware Set").description("10-piece premium non-stick cookware set with heat-resistant handles and glass lids.")
                        .sku("SKU-HOME-002").price(new BigDecimal("149.99")).categoryId(home.getId()).imageUrl("/products/cookware.jpg").build()
        );

        productRepository.saveAll(products);
        log.info("Loaded {} categories and {} products", 5, products.size());
    }
}
