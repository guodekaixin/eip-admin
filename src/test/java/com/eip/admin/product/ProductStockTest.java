package com.eip.admin.product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 验证库存扣减的HTTP契约、数据库结果和Service参数保护。
 * 每条测试使用固定夹具，并在结束后回滚数据库修改。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Sql("/sql/products-fixture.sql")
class ProductStockTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductService productService;

    /**
     * 合法扣减后，目标商品库存减少，其他商品保持原值。
     */
    @Test
    void shouldDeductStockWithoutChangingOtherProduct()
            throws Exception {

        mockMvc.perform(post("/products/1/stock/deduct")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantity": 3}
                                """))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.stock").value(17));

        mockMvc.perform(get("/products/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.stock").value(50));
    }

    /**
     * 允许刚好扣完库存；之后再次扣减必须失败。
     */
    @Test
    void shouldAllowExactDeductionAndRejectFurtherDeduction()
            throws Exception {

        mockMvc.perform(post("/products/1/stock/deduct")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantity": 20}
                                """))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/products/1/stock/deduct")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantity": 1}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code")
                        .value("INSUFFICIENT_STOCK"));

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.stock").value(0));
    }

    /**
     * 库存不足时返回409，并保持原库存。
     */
    @Test
    void shouldRejectInsufficientStockWithoutChangingIt()
            throws Exception {

        mockMvc.perform(post("/products/1/stock/deduct")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantity": 21}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code")
                        .value("INSUFFICIENT_STOCK"))
                .andExpect(jsonPath("$.message")
                        .value("商品 1 库存不足"));

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.stock").value(20));
    }

    /**
     * 对不存在的商品扣减，返回统一404响应。
     */
    @Test
    void shouldReturn404ForMissingProduct() throws Exception {
        mockMvc.perform(post("/products/999/stock/deduct")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantity": 1}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code")
                        .value("PRODUCT_NOT_FOUND"));
    }

    /**
     * 数量为0的HTTP请求被参数校验拒绝。
     */
    @Test
    void shouldRejectZeroQuantity() throws Exception {
        mockMvc.perform(post("/products/1/stock/deduct")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantity": 0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message")
                        .value("quantity: 扣减数量必须大于0"));

        mockMvc.perform(get("/products/1"))
                .andExpect(jsonPath("$.data.stock").value(20));
    }

    /**
     * 缺失数量的HTTP请求被非空校验拒绝。
     */
    @Test
    void shouldRejectMissingQuantity() throws Exception {
        mockMvc.perform(post("/products/1/stock/deduct")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message")
                        .value("quantity: 扣减数量不能为空"));
    }

    /**
     * 直接调用Service时，也不能用负数量意外增加库存。
     */
    @Test
    void shouldRejectNegativeQuantityForJavaCaller() {
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.deductStock(1L, -3)
        );

        Product product = productService.findById(1L)
                .orElseThrow();

        assertEquals(20, product.stock());
    }
}