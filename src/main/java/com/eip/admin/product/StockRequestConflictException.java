package com.eip.admin.product;

/**
 * 同一个成功请求号被用于不同的商品或数量。
 */
public class StockRequestConflictException extends RuntimeException {

    public StockRequestConflictException() {
        super("请求号已用于其他扣减参数，请勿更改原请求内容");
    }
}