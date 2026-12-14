package com.example.product.repository;

import com.example.product.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * In-memory product repository (no database).
 * Contains products from Electronics, Books, Home and Accessories,
 * some available and some unavailable.
 */
public class ProductRepository {

    private final List<Product> products = new ArrayList<>();

    public ProductRepository() {
        products.add(createProduct(1, "Wireless Mouse",
                "Ergonomic 2.4 GHz wireless mouse", 24.99, true, "Electronics", 4.5f));
        products.add(createProduct(2, "Mechanical Keyboard",
                "Tenkeyless keyboard with brown switches", 89.90, true, "Electronics", 4.7f));
        products.add(createProduct(3, "Bluetooth Headphones",
                "Over-ear noise-cancelling headphones", 199.00, false, "Electronics", 4.6f));
        products.add(createProduct(4, "Clean Code",
                "Robert C. Martin - Agile Software Craftsmanship", 37.50, true, "Books", 4.4f));
        products.add(createProduct(5, "Design Patterns",
                "Gang of Four - Elements of Reusable OO Software", 45.00, false, "Books", 4.8f));
        products.add(createProduct(6, "Ceramic Coffee Mug",
                "350 ml dishwasher-safe mug", 12.75, true, "Home", 4.2f));
        products.add(createProduct(7, "LED Desk Lamp",
                "Dimmable desk lamp with USB port", 34.99, true, "Home", 4.3f));
        products.add(createProduct(8, "Laptop Sleeve",
                "15-inch leather laptop sleeve", 49.95, true, "Accessories", 4.1f));
        products.add(createProduct(9, "Water Bottle",
                "Insulated 750 ml steel bottle", 19.90, false, "Accessories", 4.0f));
    }

    private Product createProduct(int id, String name, String description, double price,
                                  boolean available, String category, float rating) {
        return Product.newBuilder()
                .setProductId(id)
                .setName(name)
                .setDescription(description)
                .setPrice(price)
                .setAvailable(available)
                .setCategory(category)
                .setRating(rating)          // Task 5.2 - new field
                .build();
    }

    public Optional<Product> findById(int productId) {
        for (Product product : products) {
            if (product.getProductId() == productId) {
                return Optional.of(product);
            }
        }
        return Optional.empty();
    }

    public List<Product> findAll() {
        return new ArrayList<>(products);
    }

    public List<Product> findAvailable() {
        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            if (product.getAvailable()) {
                result.add(product);
            }
        }
        return result;
    }
}
