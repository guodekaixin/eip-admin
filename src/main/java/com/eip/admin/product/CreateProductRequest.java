package com.eip.admin.product;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateProductRequest(
        @NotBlank(message = "商品名称不能为空")
        @Size(max = 100, message = "商品名称不能超过100个字符")
        String name,

        @NotNull(message = "价格不能为空")
        @DecimalMin(
                value = "0.00",
                inclusive = false,
                message = "价格必须大于0"
        )
        @Digits(
                integer = 10,
                fraction = 2,
                message = "价格最多10位整数、2位小数"
        )
        BigDecimal price,

        @NotNull(message = "库存不能为空")
        @Min(value = 0, message = "库存不能小于0")
        Integer stock
) {
}