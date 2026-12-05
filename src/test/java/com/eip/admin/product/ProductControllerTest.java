package com.eip.admin.product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.hamcrest.Matchers.nullValue;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Sql("/sql/products-fixture.sql")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnProductList() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].name").value("机械键盘"));
    }

    @Test
    void shouldReturnProductDetail() throws Exception {
        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("机械键盘"))
                .andExpect(jsonPath("$.data.stock").value(20));
    }

    @Test
    void shouldReturn404WhenProductDoesNotExist() throws Exception {
        mockMvc.perform(get("/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("商品 999 不存在"))
                .andExpect(jsonPath("$.data", nullValue()));
    }
    @Test
    void shouldReturn400WhenProductIdIsInvalid() throws Exception {
        mockMvc.perform(get("/products/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
                .andExpect(jsonPath("$.message").value("请求参数格式错误"));
    }
    @Test
    void shouldCreateProductAndFindIt() throws Exception {
        var result = mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "显示器",
                                  "price": 1299.00,
                                  "stock": 10
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.id").isNumber())
                .andExpect(jsonPath("$.data.name").value("显示器"))
                .andReturn();

        String location = result.getResponse()
                .getHeader("Location");

        assertNotNull(location);

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("显示器"))
                .andExpect(jsonPath("$.data.stock").value(10));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3));
    }
    @Test
    void shouldRejectBlankNameWithoutSaving() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "   ",
                              "price": 99.90,
                              "stock": 10
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message")
                        .value("name: 商品名称不能为空"));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));
    }
    @Test
    void shouldRejectZeroPriceWithoutSaving() throws Exception {
        assertRejectedWithoutSaving(
                """
                {
                  "name": "显示器",
                  "price": 0.00,
                  "stock": 10
                }
                """,
                "VALIDATION_FAILED",
                "price: 价格必须大于0"
        );
    }

    @Test
    void shouldRejectPriceWithTooManyDecimalPlacesWithoutSaving()
            throws Exception {

        assertRejectedWithoutSaving(
                """
                {
                  "name": "显示器",
                  "price": 19.999,
                  "stock": 10
                }
                """,
                "VALIDATION_FAILED",
                "price: 价格最多10位整数、2位小数"
        );
    }

    @Test
    void shouldRejectNegativeStockWithoutSaving() throws Exception {
        assertRejectedWithoutSaving(
                """
                {
                  "name": "显示器",
                  "price": 99.90,
                  "stock": -1
                }
                """,
                "VALIDATION_FAILED",
                "stock: 库存不能小于0"
        );
    }

    @Test
    void shouldRejectMissingStockWithoutSaving() throws Exception {
        assertRejectedWithoutSaving(
                """
                {
                  "name": "显示器",
                  "price": 99.90
                }
                """,
                "VALIDATION_FAILED",
                "stock: 库存不能为空"
        );
    }

    @Test
    void shouldRejectMalformedJsonWithoutSaving() throws Exception {
        assertRejectedWithoutSaving(
                "{",
                "INVALID_REQUEST_BODY",
                "请求体格式错误"
        );
    }

    private void assertRejectedWithoutSaving(
            String requestBody,
            String expectedCode,
            String expectedMessage) throws Exception {

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(expectedCode))
                .andExpect(jsonPath("$.message").value(expectedMessage))
                .andExpect(jsonPath("$.data", nullValue()));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));
    }
    @Test
    void shouldUpdateProductAndFindUpdatedData() throws Exception {
        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "升级机械键盘",
                                  "price": 299.00,
                                  "stock": 15
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name")
                        .value("升级机械键盘"))
                .andExpect(jsonPath("$.data.stock").value(15));

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name")
                        .value("升级机械键盘"))
                .andExpect(jsonPath("$.data.price").value(299.0))
                .andExpect(jsonPath("$.data.stock").value(15));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    void shouldReturn404WhenUpdatingMissingProduct()
            throws Exception {

        mockMvc.perform(put("/products/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "不存在的商品",
                                  "price": 99.00,
                                  "stock": 10
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code")
                        .value("PRODUCT_NOT_FOUND"))
                .andExpect(jsonPath("$.message")
                        .value("商品 999 不存在"));

        mockMvc.perform(get("/products/999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    void shouldRejectInvalidUpdateWithoutChangingProduct()
            throws Exception {

        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "不应保存的名称",
                                  "price": 0.00,
                                  "stock": 15
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message")
                        .value("price: 价格必须大于0"));

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name")
                        .value("机械键盘"))
                .andExpect(jsonPath("$.data.price").value(199.0))
                .andExpect(jsonPath("$.data.stock").value(20));
    }

    @Test
    void shouldRejectUpdateWhenStockIsMissing()
            throws Exception {

        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "不应保存的名称",
                                  "price": 299.00
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message")
                        .value("stock: 库存不能为空"));

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name")
                        .value("机械键盘"))
                .andExpect(jsonPath("$.data.price").value(199.0))
                .andExpect(jsonPath("$.data.stock").value(20));
    }

    @Test
    void shouldDeleteProductAndRejectRepeatedDeletion()
            throws Exception {

        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code")
                        .value("PRODUCT_NOT_FOUND"));

        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code")
                        .value("PRODUCT_NOT_FOUND"));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(2));
    }

    @Test
    void shouldReturn404WhenDeletingMissingProduct()
            throws Exception {

        mockMvc.perform(delete("/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code")
                        .value("PRODUCT_NOT_FOUND"))
                .andExpect(jsonPath("$.message")
                        .value("商品 999 不存在"));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));
    }
    @Test
    void shouldAllowUpdatingProductWithUnchangedValues()
            throws Exception {

        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "机械键盘",
                                  "price": 199.00,
                                  "stock": 20
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("机械键盘"))
                .andExpect(jsonPath("$.data.stock").value(20));
    }
}