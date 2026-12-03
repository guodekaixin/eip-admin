package com.eip.admin.product;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProductService {

    private final ConcurrentHashMap<Long, Product> products =
            new ConcurrentHashMap<>();

    private final AtomicLong idGenerator = new AtomicLong(2);

    public ProductService() {
        products.put(1L,
                new Product(1L, "机械键盘",
                        new BigDecimal("199.00"), 20));

        products.put(2L,
                new Product(2L, "无线鼠标",
                        new BigDecimal("99.90"), 50));
    }

    public List<Product> listProducts() {
        return products.values().stream()
                .sorted(Comparator.comparingLong(Product::id))
                .toList();
    }

    public Optional<Product> findById(long id) {
        return Optional.ofNullable(products.get(id));
    }

    public Product createProduct(
            String name, BigDecimal price, int stock) {

        long id = idGenerator.incrementAndGet();
        Product product = new Product(
                id, name.strip(), price, stock);

        products.put(id, product);
        return product;
    }
    public Optional<Product> updateProduct(
            long id,
            String name,
            BigDecimal price,
            int stock) {

        Product updated = products.computeIfPresent(
                id,
                (key, existing) -> new Product(
                        existing.id(),
                        name.strip(),
                        price,
                        stock
                )
        );

        return Optional.ofNullable(updated);
    }

    public boolean deleteProduct(long id) {
        return products.remove(id) != null;
    }
}