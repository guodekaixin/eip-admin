package com.eip.admin.product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Sql("/sql/products-query-fixture.sql")
class ProductQueryTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldUseDefaultPagination() throws Exception {
        mockMvc.perform(get("/products/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(20))
                .andExpect(jsonPath("$.data.total").value(5))
                .andExpect(jsonPath("$.data.totalPages").value(1))
                .andExpect(jsonPath("$.data.items.length()").value(5));

        mockMvc.perform(get("/products/page")
                        .param("name", "   "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(5));
    }

    @Test
    void shouldReturnSecondPageInIdOrder() throws Exception {
        mockMvc.perform(get("/products/page")
                        .param("page", "2")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(5))
                .andExpect(jsonPath("$.data.totalPages").value(3))
                .andExpect(jsonPath("$.data.items.length()").value(2))
                .andExpect(jsonPath("$.data.items[0].id").value(103))
                .andExpect(jsonPath("$.data.items[1].id").value(104));
    }

    @Test
    void shouldFilterByTrimmedNamePrefix() throws Exception {
        mockMvc.perform(get("/products/page")
                        .param("name", "  机械  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(2))
                .andExpect(jsonPath("$.data.items.length()").value(2))
                .andExpect(jsonPath("$.data.items[0].id").value(101))
                .andExpect(jsonPath("$.data.items[1].id").value(102));
    }

    @Test
    void shouldPaginateFilteredResults() throws Exception {
        mockMvc.perform(get("/products/page")
                        .param("name", "机械")
                        .param("page", "2")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.items.length()").value(1))
                .andExpect(jsonPath("$.data.items[0].id").value(102));
    }

    @Test
    void shouldReturnEmptyPageWhenNothingMatches() throws Exception {
        mockMvc.perform(get("/products/page")
                        .param("name", "不存在"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.totalPages").value(0))
                .andExpect(jsonPath("$.data.items").isEmpty());
    }

    @Test
    void shouldKeepTotalWhenPageIsBeyondLastPage() throws Exception {
        mockMvc.perform(get("/products/page")
                        .param("page", "4")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(5))
                .andExpect(jsonPath("$.data.totalPages").value(3))
                .andExpect(jsonPath("$.data.items").isEmpty());
    }

    @Test
    void shouldRejectZeroPage() throws Exception {
        mockMvc.perform(get("/products/page")
                        .param("page", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_QUERY"))
                .andExpect(jsonPath("$.message")
                        .value("page必须大于等于1"));
    }

    @Test
    void shouldRejectSizeOutsideAllowedRange() throws Exception {
        mockMvc.perform(get("/products/page")
                        .param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_QUERY"))
                .andExpect(jsonPath("$.message")
                        .value("size必须在1到100之间"));

        mockMvc.perform(get("/products/page")
                        .param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_QUERY"));
    }

    @Test
    void shouldRejectNonNumericPage() throws Exception {
        mockMvc.perform(get("/products/page")
                        .param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("INVALID_PARAMETER"));
    }

    @Test
    void shouldTreatPercentAsLiteralCharacter() throws Exception {
        mockMvc.perform(get("/products/page")
                        .param("name", "100%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.items.length()").value(1))
                .andExpect(jsonPath("$.data.items[0].id").value(104));
    }

    @Test
    void shouldHandleLargePageWithoutIntegerOverflow()
            throws Exception {

        mockMvc.perform(get("/products/page")
                        .param("page", "2147483647")
                        .param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(5))
                .andExpect(jsonPath("$.data.items").isEmpty());
    }

    @Test
    void shouldRejectOverlongName() throws Exception {
        mockMvc.perform(get("/products/page")
                        .param("name", "a".repeat(101)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_QUERY"))
                .andExpect(jsonPath("$.message")
                        .value("name不能超过100个字符"));
    }
}