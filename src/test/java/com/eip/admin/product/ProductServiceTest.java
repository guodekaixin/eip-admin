package com.eip.admin.product;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {

    private final ProductService productService = new ProductService();

    @Test
    void shouldReturnAllProducts() {
        var products = productService.listProducts();

        assertEquals(2, products.size());
        assertEquals("机械键盘", products.get(0).name());
    }

    @Test
    void shouldFindExistingProduct() {
        Product product = productService.findById(1L)
                .orElseThrow();

        assertEquals(1L, product.id());
        assertEquals("机械键盘", product.name());
        assertEquals(new BigDecimal("199.00"), product.price());
        assertEquals(20, product.stock());
    }

    @Test
    void shouldReturnEmptyWhenProductDoesNotExist() {
        assertTrue(productService.findById(999L).isEmpty());
    }
}