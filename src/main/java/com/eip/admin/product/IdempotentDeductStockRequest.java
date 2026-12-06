package com.eip.admin.product;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * 幂等扣减请求：新操作生成新请求号，重试复用原请求号。
 */
public record IdempotentDeductStockRequest(
        @NotBlank(message = "请求号不能为空")
        @Pattern(
                regexp = "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}",
                message = "请求号必须是小写标准UUID"
        )
        String requestId,

        @NotNull(message = "扣减数量不能为空")
        @Min(value = 1, message = "扣减数量必须大于0")
        Integer quantity
) {
}