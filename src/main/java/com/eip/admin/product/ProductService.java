package com.eip.admin.product;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final List<Product> products = List.of(
            new Product(1L, "机械键盘", new BigDecimal("199.00"), 20),
            new Product(2L, "无线鼠标", new BigDecimal("99.90"), 50)
    );

    public List<Product> listProducts() {
        return products;
    }

    public Optional<Product> findById(long id) {
        return products.stream()
                .filter(product -> product.id() == id)
                .findFirst();
    }
}