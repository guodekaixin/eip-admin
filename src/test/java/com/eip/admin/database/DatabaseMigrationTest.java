package com.eip.admin.database;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.assertTrue;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class DatabaseMigrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private DataSource dataSource;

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
    @Test
    void shouldApplyProductNameIndexMigration() {
        Integer appliedCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM flyway_schema_history
                WHERE version = '2'
                  AND success = TRUE
                """,
                Integer.class
        );

        assertEquals(Integer.valueOf(1), appliedCount);
    }

    @Test
    void shouldCreateIndexOnProductName() throws Exception {
        boolean found = false;

        try (Connection connection = dataSource.getConnection();
             ResultSet indexes = connection.getMetaData()
                     .getIndexInfo(
                             connection.getCatalog(),
                             connection.getSchema(),
                             "products",
                             false,
                             false
                     )) {

            while (indexes.next()) {
                String indexName = indexes.getString("INDEX_NAME");
                String columnName = indexes.getString("COLUMN_NAME");

                if ("idx_products_name".equalsIgnoreCase(indexName)
                        && "name".equalsIgnoreCase(columnName)) {
                    found = true;
                    break;
                }
            }
        }

        assertTrue(found, "应存在建立在name列上的idx_products_name索引");
    }
}