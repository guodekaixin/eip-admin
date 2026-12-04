package com.eip.admin.product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Sql("/sql/products-fixture.sql")
class ProductServiceTest {

    @Autowired
    private ProductService productService;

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
        Product created = productService.createProduct(
                "显示器",
                new BigDecimal("1299.00"),
                10
        );

        Product saved = productService.findById(created.id())
                .orElseThrow();

        assertEquals(created, saved);
        assertEquals("显示器", saved.name());
        assertEquals(new BigDecimal("1299.00"), saved.price());
        assertEquals(10, saved.stock());
        assertEquals(3, productService.listProducts().size());
    }

    @Test
    void shouldAssignDifferentIdsAndKeepBothProducts() {
        Product first = productService.createProduct(
                "显示器",
                new BigDecimal("1299.00"),
                10
        );

        Product second = productService.createProduct(
                "耳机",
                new BigDecimal("299.00"),
                30
        );

        assertNotEquals(first.id(), second.id());

        assertEquals(
                first,
                productService.findById(first.id()).orElseThrow()
        );

        assertEquals(
                second,
                productService.findById(second.id()).orElseThrow()
        );

        assertEquals(4, productService.listProducts().size());
    }

    @Test
    void shouldUpdateExistingProductWithoutChangingId() {
        Product updated = productService.updateProduct(
                1L,
                "升级机械键盘",
                new BigDecimal("299.00"),
                15
        ).orElseThrow();

        assertEquals(1L, updated.id());
        assertEquals("升级机械键盘", updated.name());
        assertEquals(new BigDecimal("299.00"), updated.price());
        assertEquals(15, updated.stock());

        Product saved = productService.findById(1L)
                .orElseThrow();

        assertEquals(updated, saved);
        assertEquals(2, productService.listProducts().size());

        Product other = productService.findById(2L)
                .orElseThrow();

        assertEquals("无线鼠标", other.name());
    }

    @Test
    void shouldNotCreateProductWhenUpdatingMissingProduct() {
        var result = productService.updateProduct(
                999L,
                "不存在的商品",
                new BigDecimal("99.00"),
                10
        );

        assertTrue(result.isEmpty());
        assertTrue(productService.findById(999L).isEmpty());
        assertEquals(2, productService.listProducts().size());
    }

    @Test
    void shouldDeleteExistingProduct() {
        boolean deleted = productService.deleteProduct(1L);

        assertTrue(deleted);
        assertTrue(productService.findById(1L).isEmpty());
        assertTrue(productService.findById(2L).isPresent());
        assertEquals(1, productService.listProducts().size());
    }

    @Test
    void shouldReturnFalseWhenDeletingMissingProduct() {
        boolean deleted = productService.deleteProduct(999L);

        assertFalse(deleted);
        assertEquals(2, productService.listProducts().size());
        assertTrue(productService.findById(1L).isPresent());
        assertTrue(productService.findById(2L).isPresent());
    }

    @Test
    void shouldAllowUpdatingProductWithUnchangedValues() {
        var result = productService.updateProduct(
                1L,
                "机械键盘",
                new BigDecimal("199.00"),
                20
        );

        assertTrue(result.isPresent());
        assertEquals(1L, result.orElseThrow().id());
        assertEquals(2, productService.listProducts().size());
    }
}