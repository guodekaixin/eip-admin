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
    @Test
    void shouldUpdateExistingProductWithoutChangingId() {
        ProductService service = new ProductService();

        Product updated = service.updateProduct(
                1L,
                "升级机械键盘",
                new BigDecimal("299.00"),
                15
        ).orElseThrow();

        assertEquals(1L, updated.id());
        assertEquals("升级机械键盘", updated.name());
        assertEquals(new BigDecimal("299.00"), updated.price());
        assertEquals(15, updated.stock());

        Product saved = service.findById(1L).orElseThrow();

        assertEquals(updated, saved);
        assertEquals(2, service.listProducts().size());

        Product other = service.findById(2L).orElseThrow();
        assertEquals("无线鼠标", other.name());
    }

    @Test
    void shouldNotCreateProductWhenUpdatingMissingProduct() {
        ProductService service = new ProductService();

        var result = service.updateProduct(
                999L,
                "不存在的商品",
                new BigDecimal("99.00"),
                10
        );

        assertTrue(result.isEmpty());
        assertTrue(service.findById(999L).isEmpty());
        assertEquals(2, service.listProducts().size());
    }

    @Test
    void shouldDeleteExistingProduct() {
        ProductService service = new ProductService();

        boolean deleted = service.deleteProduct(1L);

        assertTrue(deleted);
        assertTrue(service.findById(1L).isEmpty());
        assertTrue(service.findById(2L).isPresent());
        assertEquals(1, service.listProducts().size());
    }

    @Test
    void shouldReturnFalseWhenDeletingMissingProduct() {
        ProductService service = new ProductService();

        boolean deleted = service.deleteProduct(999L);

        assertFalse(deleted);
        assertEquals(2, service.listProducts().size());
        assertTrue(service.findById(1L).isPresent());
        assertTrue(service.findById(2L).isPresent());
    }
}