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
    @Test
    void shouldSaveCreatedProductAndFindItById() {
        ProductService service = new ProductService();

        Product created = service.createProduct(
                "显示器",
                new BigDecimal("1299.00"),
                10
        );

        Product saved = service.findById(created.id())
                .orElseThrow();

        assertEquals(created, saved);
        assertEquals("显示器", saved.name());
        assertEquals(new BigDecimal("1299.00"), saved.price());
        assertEquals(10, saved.stock());
        assertEquals(3, service.listProducts().size());
    }

    @Test
    void shouldAssignDifferentIdsAndKeepBothProducts() {
        ProductService service = new ProductService();

        Product first = service.createProduct(
                "显示器",
                new BigDecimal("1299.00"),
                10
        );

        Product second = service.createProduct(
                "耳机",
                new BigDecimal("299.00"),
                30
        );

        assertNotEquals(first.id(), second.id());

        Product savedFirst = service.findById(first.id())
                .orElseThrow();

        Product savedSecond = service.findById(second.id())
                .orElseThrow();

        assertEquals(first, savedFirst);
        assertEquals(second, savedSecond);
        assertEquals(4, service.listProducts().size());
    }
}