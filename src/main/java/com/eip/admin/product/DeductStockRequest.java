package com.eip.admin.product;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 库存扣减请求：数量必须填写，并且至少为1。
 */
public record DeductStockRequest(
        @NotNull(message = "扣减数量不能为空")
        @Min(value = 1, message = "扣减数量必须大于0")
        Integer quantity
) {
}