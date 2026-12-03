package com.eip.admin.database;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class DatabaseMigrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldApplyInitialMigration() {
        Integer appliedCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM flyway_schema_history
                WHERE version = '1'
                  AND success = TRUE
                """,
                Integer.class
        );

        assertEquals(Integer.valueOf(1), appliedCount);
    }

    @Test
    @Transactional
    void shouldInsertAndReadProduct() {
        int insertedRows = jdbcTemplate.update(
                """
                INSERT INTO products (name, price, stock)
                VALUES (?, ?, ?)
                """,
                "数据库连通测试",
                new BigDecimal("88.80"),
                7
        );

        assertEquals(1, insertedRows);

        BigDecimal price = jdbcTemplate.queryForObject(
                """
                SELECT price
                FROM products
                WHERE name = ?
                """,
                BigDecimal.class,
                "数据库连通测试"
        );

        Integer stock = jdbcTemplate.queryForObject(
                """
                SELECT stock
                FROM products
                WHERE name = ?
                """,
                Integer.class,
                "数据库连通测试"
        );

        assertEquals(new BigDecimal("88.80"), price);
        assertEquals(Integer.valueOf(7), stock);
    }
}