package com.eip.admin.product;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> listProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> findById(long id) {
        return productRepository.findById(id);
    }

    @Transactional
    public Product createProduct(
            String name,
            BigDecimal price,
            int stock) {

        return productRepository.insert(
                name.strip(),
                price,
                stock
        );
    }

    @Transactional
    public Optional<Product> updateProduct(
            long id,
            String name,
            BigDecimal price,
            int stock) {

        String normalizedName = name.strip();

        boolean updated = productRepository.update(
                id,
                normalizedName,
                price,
                stock
        );

        if (!updated) {
            return Optional.empty();
        }

        return Optional.of(
                new Product(id, normalizedName, price, stock)
        );
    }

    @Transactional
    public boolean deleteProduct(long id) {
        return productRepository.deleteById(id);
    }
}