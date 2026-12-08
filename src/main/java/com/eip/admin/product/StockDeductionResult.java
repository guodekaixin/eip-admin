package com.eip.admin.product;

/**
 * 一笔已经成功提交的库存扣减回执。
 * quantity表示原请求扣减数量，不表示当前剩余库存。
 */
public record StockDeductionResult(
        String requestId,
        long productId,
        int quantity,
        String status
) {
}