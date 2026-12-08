package com.eip.admin.product;

/**
 * 当前没有找到与商品和请求号匹配的成功扣减记录。
 */
public class StockDeductionNotFoundException
        extends RuntimeException {

    public StockDeductionNotFoundException() {
        super("未找到该商品对应的成功扣减记录");
    }
}