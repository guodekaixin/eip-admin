package com.eip.admin.product;

/**
 * 商品存在，但当前库存不足以完成扣减。
 */
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(long productId) {
        super("商品 " + productId + " 库存不足");
    }
}