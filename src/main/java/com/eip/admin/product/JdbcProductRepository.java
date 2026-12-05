package com.eip.admin.product;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcProductRepository implements ProductRepository {

    private static final RowMapper<Product> PRODUCT_ROW_MAPPER =
            (resultSet, rowNum) -> new Product(
                    resultSet.getLong("id"),
                    resultSet.getString("name"),
                    resultSet.getBigDecimal("price"),
                    resultSet.getInt("stock")
            );

    private final JdbcTemplate jdbcTemplate;

    public JdbcProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Product> findAll() {
        return jdbcTemplate.query(
                """
                SELECT id, name, price, stock
                FROM products
                ORDER BY id
                """,
                PRODUCT_ROW_MAPPER
        );
    }

    @Override
    public Optional<Product> findById(long id) {
        List<Product> products = jdbcTemplate.query(
                """
                SELECT id, name, price, stock
                FROM products
                WHERE id = ?
                """,
                PRODUCT_ROW_MAPPER,
                id
        );

        return products.stream().findFirst();
    }

    @Override
    public Product insert(
            String name,
            BigDecimal price,
            int stock) {

        String sql = """
                INSERT INTO products (name, price, stock)
                VALUES (?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        int insertedRows = jdbcTemplate.update(
                connection -> {
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    sql,
                                    new String[]{"id"}
                            );

                    statement.setString(1, name);
                    statement.setBigDecimal(2, price);
                    statement.setInt(3, stock);

                    return statement;
                },
                keyHolder
        );

        Number generatedId = keyHolder.getKey();

        if (insertedRows != 1 || generatedId == null) {
            throw new IllegalStateException(
                    "创建商品失败：未取得数据库生成的ID");
        }

        return new Product(
                generatedId.longValue(),
                name,
                price,
                stock
        );
    }

    @Override
    public boolean update(
            long id,
            String name,
            BigDecimal price,
            int stock) {

        int updatedRows = jdbcTemplate.update(
                """
                UPDATE products
                SET name = ?,
                    price = ?,
                    stock = ?
                WHERE id = ?
                """,
                name,
                price,
                stock,
                id
        );

        return updatedRows > 0;
    }

    @Override
    public boolean deleteById(long id) {
        int deletedRows = jdbcTemplate.update(
                """
                DELETE FROM products
                WHERE id = ?
                """,
                id
        );

        return deletedRows > 0;
    }
    @Override
    public long countByNamePrefix(String namePrefix) {
        if (namePrefix.isEmpty()) {
            return jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM products",
                    Long.class
            );
        }

        return jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM products
                WHERE name LIKE ? ESCAPE '!'
                """,
                Long.class,
                toPrefixPattern(namePrefix)
        );
    }

    @Override
    public List<Product> findPage(
            String namePrefix,
            int limit,
            long offset) {

        if (namePrefix.isEmpty()) {
            return jdbcTemplate.query(
                    """
                    SELECT id, name, price, stock
                    FROM products
                    ORDER BY id
                    LIMIT ? OFFSET ?
                    """,
                    PRODUCT_ROW_MAPPER,
                    limit,
                    offset
            );
        }

        return jdbcTemplate.query(
                """
                SELECT id, name, price, stock
                FROM products
                WHERE name LIKE ? ESCAPE '!'
                ORDER BY id
                LIMIT ? OFFSET ?
                """,
                PRODUCT_ROW_MAPPER,
                toPrefixPattern(namePrefix),
                limit,
                offset
        );
    }

    private String toPrefixPattern(String namePrefix) {
        return namePrefix
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_")
                + "%";
    }
    /**
     * 将库存检查与扣减合并为一次数据库更新。
     */
    @Override
    public boolean deductStock(long id, int quantity) {
        int updatedRows = jdbcTemplate.update(
                """
                UPDATE products
                SET stock = stock - ?
                WHERE id = ?
                  AND stock >= ?
                """,
                quantity,
                id,
                quantity
        );

        return updatedRows == 1;
    }
}