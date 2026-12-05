package com.eip.admin.product;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * 保存成功扣减的业务流水，不单独管理事务。
 */
@Repository
public class StockDeductionRepository {

    private final JdbcTemplate jdbcTemplate;

    public StockDeductionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 插入一条流水；写入异常交给调用方处理事务回滚。
     */
    public void insert(long productId, int quantity) {
        int insertedRows = jdbcTemplate.update(
                """
                INSERT INTO stock_deduction_logs
                    (product_id, quantity)
                VALUES (?, ?)
                """,
                productId,
                quantity
        );

        if (insertedRows != 1) {
            throw new IllegalStateException("保存库存扣减流水失败");
        }
    }
}