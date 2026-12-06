package com.eip.admin.product;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 保存成功请求的身份与业务参数；由上层统一控制事务。
 */
@Repository
public class StockDeductionRequestRepository {

    private final JdbcTemplate jdbcTemplate;

    public StockDeductionRequestRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 先登记请求号；仅将本次插入的唯一键冲突转换为重复请求异常。
     */
    public void insert(
            String requestId,
            long productId,
            int quantity) {

        try {
            int rows = jdbcTemplate.update(
                    """
                    INSERT INTO stock_deduction_requests
                        (request_id, product_id, quantity)
                    VALUES (?, ?, ?)
                    """,
                    requestId,
                    productId,
                    quantity
            );

            if (rows != 1) {
                throw new IllegalStateException("登记扣减请求失败");
            }
        } catch (DuplicateKeyException exception) {
            throw new DuplicateRequestException(exception);
        }
    }

    /**
     * 读取原请求参数，用于区分正常重试和请求号误用。
     */
    public Optional<SavedRequest> findByRequestId(String requestId) {
        return jdbcTemplate.query(
                """
                SELECT product_id, quantity
                FROM stock_deduction_requests
                WHERE request_id = ?
                """,
                (resultSet, rowNum) -> new SavedRequest(
                        resultSet.getLong("product_id"),
                        resultSet.getInt("quantity")
                ),
                requestId
        ).stream().findFirst();
    }

    /**
     * 请求身份对应的业务参数。
     */
    public record SavedRequest(long productId, int quantity) {
    }

    /**
     * 内部控制异常：必须先退出本次事务，再处理重复请求。
     */
    public static class DuplicateRequestException
            extends RuntimeException {

        public DuplicateRequestException(Throwable cause) {
            super("扣减请求号已经存在", cause);
        }
    }
}